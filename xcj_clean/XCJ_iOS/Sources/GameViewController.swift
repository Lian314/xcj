import AVFoundation
import UIKit
import WebKit

private final class XCJSchemeHandler: NSObject, WKURLSchemeHandler {
    private let webRootURL: URL

    init(webRootURL: URL) {
        self.webRootURL = webRootURL
        super.init()
    }

    func webView(_ webView: WKWebView, start urlSchemeTask: WKURLSchemeTask) {
        guard let reqURL = urlSchemeTask.request.url else {
            urlSchemeTask.didFailWithError(NSError(domain: "XCJ", code: 400))
            return
        }
        var relPath = reqURL.path
        while relPath.hasPrefix("/") {
            relPath.removeFirst()
        }
        if relPath.isEmpty {
            relPath = "index.html"
        }

        let fileURL = webRootURL.appendingPathComponent(relPath).standardizedFileURL
        guard fileURL.path.hasPrefix(webRootURL.standardizedFileURL.path),
              let data = try? Data(contentsOf: fileURL) else {
            let resp = HTTPURLResponse(
                url: reqURL,
                statusCode: 404,
                httpVersion: "HTTP/1.1",
                headerFields: ["Content-Length": "0"]
            )!
            urlSchemeTask.didReceive(resp)
            urlSchemeTask.didFinish()
            return
        }

        let mime = mimeType(for: fileURL.pathExtension.lowercased())
        let resp = HTTPURLResponse(
            url: reqURL,
            statusCode: 200,
            httpVersion: "HTTP/1.1",
            headerFields: [
                "Content-Type": mime,
                "Content-Length": "\(data.count)",
                "Cache-Control": "no-cache"
            ]
        )!
        urlSchemeTask.didReceive(resp)
        urlSchemeTask.didReceive(data)
        urlSchemeTask.didFinish()
    }

    func webView(_ webView: WKWebView, stop urlSchemeTask: WKURLSchemeTask) {
    }

    private func mimeType(for ext: String) -> String {
        switch ext {
        case "html": return "text/html; charset=utf-8"
        case "js": return "application/javascript; charset=utf-8"
        case "json": return "application/json; charset=utf-8"
        case "png": return "image/png"
        case "jpg", "jpeg": return "image/jpeg"
        case "mp3": return "audio/mpeg"
        case "css": return "text/css; charset=utf-8"
        default: return "application/octet-stream"
        }
    }
}

final class GameViewController: UIViewController, WKScriptMessageHandler, WKNavigationDelegate {
    private var webView: WKWebView!
    private var pageReady = false

    private var bgmPlayers: [Int: AVAudioPlayer] = [:]
    private var activeBgmId: Int?
    private var bgmWasPlaying = false
    private var bgmVolume: Float = 0.65
    private var activeSfxPlayers: [AVAudioPlayer] = []

    private var rmsDirectory: URL {
        let docs = FileManager.default.urls(for: .documentDirectory, in: .userDomainMask).first!
        let dir = docs.appendingPathComponent("xcj_rms", isDirectory: true)
        try? FileManager.default.createDirectory(at: dir, withIntermediateDirectories: true)
        return dir
    }

    private var webRootURL: URL {
        Bundle.main.resourceURL!.appendingPathComponent("WebApp", isDirectory: true)
    }

    override var supportedInterfaceOrientations: UIInterfaceOrientationMask { .landscape }
    override var preferredInterfaceOrientationForPresentation: UIInterfaceOrientation { .landscapeRight }
    override var prefersStatusBarHidden: Bool { true }
    override var prefersHomeIndicatorAutoHidden: Bool { true }

    deinit {
        NotificationCenter.default.removeObserver(self)
    }

    override func viewDidLoad() {
        super.viewDidLoad()
        view.backgroundColor = .black
        configureAudioSession()

        let config = WKWebViewConfiguration()
        config.allowsInlineMediaPlayback = true
        config.mediaTypesRequiringUserActionForPlayback = []
        config.setURLSchemeHandler(XCJSchemeHandler(webRootURL: webRootURL), forURLScheme: "xcj")

        let uc = WKUserContentController()
        uc.add(self, name: "xcjAudio")
        uc.add(self, name: "xcjRms")
        if let seedScript = buildInitialSeedScript() {
            uc.addUserScript(WKUserScript(source: seedScript, injectionTime: .atDocumentStart, forMainFrameOnly: true))
        }
        config.userContentController = uc

        webView = WKWebView(frame: view.bounds, configuration: config)
        webView.navigationDelegate = self
        webView.autoresizingMask = [.flexibleWidth, .flexibleHeight]
        webView.isOpaque = false
        webView.backgroundColor = .black
        webView.scrollView.backgroundColor = .black
        webView.scrollView.isScrollEnabled = false
        webView.scrollView.bounces = false
        webView.scrollView.contentInsetAdjustmentBehavior = .never
        view.addSubview(webView)

        if let startURL = URL(string: "xcj://app/index.html") {
            webView.load(URLRequest(url: startURL))
        }
    }

    override func viewSafeAreaInsetsDidChange() {
        super.viewSafeAreaInsetsDidChange()
        pushSafeInsetsToJS()
    }

    override func viewDidLayoutSubviews() {
        super.viewDidLayoutSubviews()
        pushSafeInsetsToJS()
    }

    func webView(_ webView: WKWebView, didFinish navigation: WKNavigation!) {
        pageReady = true
        pushSafeInsetsToJS()
    }

    private func buildInitialSeedScript() -> String? {
        var rmsDict: [String: String] = [:]
        if let files = try? FileManager.default.contentsOfDirectory(at: rmsDirectory, includingPropertiesForKeys: nil) {
            for f in files where f.pathExtension == "rms" {
                let rawName = f.deletingPathExtension().lastPathComponent
                if let name = rawName.removingPercentEncoding,
                   let txt = try? String(contentsOf: f, encoding: .utf8) {
                    rmsDict[name] = txt
                }
            }
        }
        guard let data = try? JSONSerialization.data(withJSONObject: rmsDict, options: []),
              let jsonStr = String(data: data, encoding: .utf8) else {
            return nil
        }
        return "window.__xcjRmsCache = \(jsonStr);"
    }

    private func pushSafeInsetsToJS() {
        guard let webView = webView else { return }
        let insets = view.safeAreaInsets
        let js = String(
            format: "if (window.xcjUpdateSafeInsets) window.xcjUpdateSafeInsets(%.2f, %.2f, %.2f, %.2f);",
            insets.left, insets.top, insets.right, insets.bottom
        )
        webView.evaluateJavaScript(js, completionHandler: nil)
    }

    private func configureAudioSession() {
        let session = AVAudioSession.sharedInstance()
        try? session.setCategory(.ambient, mode: .default, options: [.mixWithOthers])
        try? session.setActive(true)
        NotificationCenter.default.addObserver(
            self,
            selector: #selector(handleAudioInterruption(_:)),
            name: AVAudioSession.interruptionNotification,
            object: session
        )
    }

    @objc private func handleAudioInterruption(_ notification: Notification) {
        guard let info = notification.userInfo,
              let typeRaw = info[AVAudioSessionInterruptionTypeKey] as? UInt,
              let type = AVAudioSession.InterruptionType(rawValue: typeRaw) else {
            return
        }
        if type == .began {
            if let id = activeBgmId, let p = bgmPlayers[id], p.isPlaying {
                p.pause()
                bgmWasPlaying = true
            }
        } else if type == .ended {
            let optsRaw = info[AVAudioSessionInterruptionOptionKey] as? UInt ?? 0
            let opts = AVAudioSession.InterruptionOptions(rawValue: optsRaw)
            try? AVAudioSession.sharedInstance().setActive(true)
            if opts.contains(.shouldResume), bgmWasPlaying, let id = activeBgmId, let p = bgmPlayers[id] {
                p.play()
            }
            bgmWasPlaying = false
        }
    }

    func handleAppBackground() {
        if let id = activeBgmId, let p = bgmPlayers[id], p.isPlaying {
            p.pause()
            bgmWasPlaying = true
        }
        webView?.evaluateJavaScript("if (window.__xcjAppLifecycle) window.__xcjAppLifecycle(false);", completionHandler: nil)
    }

    func handleAppForeground() {
        try? AVAudioSession.sharedInstance().setActive(true)
        if bgmWasPlaying, let id = activeBgmId, let p = bgmPlayers[id] {
            p.play()
        }
        bgmWasPlaying = false
        webView?.evaluateJavaScript("if (window.__xcjAppLifecycle) window.__xcjAppLifecycle(true);", completionHandler: nil)
    }

    func userContentController(_ userContentController: WKUserContentController, didReceive message: WKScriptMessage) {
        guard let dict = message.body as? [String: Any], let op = dict["op"] as? String else {
            return
        }
        if message.name == "xcjAudio" {
            handleAudioMessage(op: op, dict: dict)
        } else if message.name == "xcjRms" {
            handleRmsMessage(op: op, dict: dict)
        }
    }

    private func handleAudioMessage(op: String, dict: [String: Any]) {
        switch op {
        case "prepareBgm":
            guard let id = dict["id"] as? Int, var path = dict["path"] as? String else { return }
            while path.hasPrefix("/") { path.removeFirst() }
            let url = webRootURL.appendingPathComponent("assets").appendingPathComponent(path)
            if bgmPlayers[id] == nil, let player = try? AVAudioPlayer(contentsOf: url) {
                player.volume = bgmVolume
                player.prepareToPlay()
                bgmPlayers[id] = player
            }
        case "playBgm":
            guard let id = dict["id"] as? Int, let player = bgmPlayers[id] else { return }
            if let prevId = activeBgmId, prevId != id, let prevPlayer = bgmPlayers[prevId] {
                prevPlayer.pause()
            }
            let loopCount = dict["loopCount"] as? Int ?? 1
            let fromStart = dict["fromStart"] as? Bool ?? false
            player.numberOfLoops = (loopCount == -1 || loopCount > 1) ? -1 : 0
            player.volume = bgmVolume
            if fromStart {
                player.currentTime = 0
            }
            activeBgmId = id
            player.play()
        case "stopBgm":
            guard let id = dict["id"] as? Int, let player = bgmPlayers[id] else { return }
            player.pause()
            if activeBgmId == id {
                bgmWasPlaying = false
            }
        case "closeBgm":
            guard let id = dict["id"] as? Int else { return }
            bgmPlayers[id]?.stop()
            bgmPlayers.removeValue(forKey: id)
            if activeBgmId == id {
                activeBgmId = nil
                bgmWasPlaying = false
            }
        case "setBgmVolume":
            let v = Float(dict["vol"] as? Double ?? 0.65)
            bgmVolume = max(0, min(1, v))
            for (_, p) in bgmPlayers {
                p.volume = bgmVolume
            }
        case "initSfx":
            break
        case "playSfx":
            guard let sfxId = dict["id"] as? Int else { return }
            let v = Float(dict["vol"] as? Double ?? 0.8)
            let url = webRootURL
                .appendingPathComponent("assets/data/effect", isDirectory: true)
                .appendingPathComponent("\(sfxId).mp3")
            activeSfxPlayers.removeAll { !$0.isPlaying }
            if activeSfxPlayers.count < 12, let sfx = try? AVAudioPlayer(contentsOf: url) {
                sfx.volume = max(0, min(1, v))
                sfx.play()
                activeSfxPlayers.append(sfx)
            }
        case "releaseSfx":
            for s in activeSfxPlayers { s.stop() }
            activeSfxPlayers.removeAll()
        default:
            break
        }
    }

    private func rmsFileURL(for name: String) -> URL {
        let encoded = name.addingPercentEncoding(withAllowedCharacters: .alphanumerics) ?? "default"
        return rmsDirectory.appendingPathComponent(encoded + ".rms")
    }

    private func handleRmsMessage(op: String, dict: [String: Any]) {
        guard let name = dict["name"] as? String else { return }
        let fileURL = rmsFileURL(for: name)
        if op == "save", let val = dict["value"] as? String {
            try? val.write(to: fileURL, atomically: true, encoding: .utf8)
        } else if op == "delete" {
            try? FileManager.default.removeItem(at: fileURL)
        }
    }
}
