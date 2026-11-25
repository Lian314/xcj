package com;

import com.CWA2DAPI.CWACommon;
import com.CWA2DAPI.CWADraw;
import com.CWA2DAPI.CWAGlobal;
import com.CWA2DAPI.cwaEX.CWAMusicEffect;
import com.CWA2DAPI.cwabase2d.CWADataManager;
import com.CWA2DAPI.cwabase2d.CWAImageManager;
import javax.microedition.lcdui.Graphics;

/* JADX INFO: loaded from: /workspaces/xcj/unpacked/classes.dex */
public class Sms extends CWACommon implements CWAGlobal {
    /** 纯单机免费模式：原计费点全部直接解锁，不再发起任何计费请求。 */
    public static final boolean FREE_MODE = true;
    public static final byte MAX_SMS = 16;
    private static final byte SEND_ALREADY = -4;
    private static final byte SEND_FAIL = -3;
    private static final byte SEND_ING = -1;
    private static final byte SEND_NONE = 0;
    private static final byte SEND_SUCCEED = -2;
    private static final byte SEND_UPDATE = 99;
    private static byte _persmsPage = 0;

    public static byte getPreSmsPage() {
        return _persmsPage;
    }
    public static boolean freeFlink = false;
    public static boolean freePackege = false;
    public static final byte isBagShopPage = -9;
    public static final byte isCheatWinPage = -7;
    public static final byte isFlintPage = -12;
    public static final byte isFlyerPage = -1;
    public static final byte isLvLockPage = -10;
    public static final byte isMoneyPage = -6;
    public static final byte isNowSavePage = -3;
    public static final byte isOpenBoxPage = -4;
    public static final byte isRelivePage = -2;
    public static final byte isRemoveEquLvPage = -8;
    public static final byte isRightShopPage = 1;
    public static final byte isScene2Page = -11;
    public static final byte isScenePage = -5;
    public static final byte smsFlyerId = 1;
    public static final byte smsGetMoney5Id = 4;
    private static String[] smsInfo = null;
    private static byte smsIntro_pageRowNum = 0;
    private static byte smsIntro_row = 0;
    private static short smsIntro_width = 0;
    private static String[] smsItemStr = null;
    public static final byte smsKillEnemyId = 5;
    public static final byte smsLvUp3Id = 3;
    public static final byte smsOpenBoxId = 2;
    private static int smsPage = 0;
    public static final byte smsReliveId = 6;
    public static final byte smsSceneId = 0;
    private static Sms smsSend;
    public static short smsMoney = 0;
    private static final String[] smsMenuStr = {"剧情全解锁", "御剑飞行", "极品宝箱", "连升5级", "金石大礼包", "翻天覆地", "原地复活"};
    public static boolean isSmsMenu = false;
    public static byte[] smsArray = new byte[1];
    private static int smsArrayIndex = 0;
    private static boolean isSecondConfirm = false;
    private static int smsPrice = 2;
    public static byte[] smsCost = {2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2};
    public static int smsState = 99;
    public static byte[] smsIdIndex = new byte[16];
    private static char[][] smsIntro = new char[50][];
    private static byte curSmsIntroIndex = 0;
    private static String promptStr = "";
    private static int widthLen = ((640 / 3) << 1) / getFontWidth();
    private static int curRow = 0;
    private boolean returnUpdate = false;
    public boolean forHolo = false;
    private int touchDownY = -1;
    private int draggedY = -1;
    private int isTouchDown = 0;

    public static boolean checkPay(int i) {
        // 免费版：全部内容默认已解锁（含剧情门禁、御剑、宝箱）。
        return FREE_MODE || smsIdIndex[i] < -99;
    }

    private static void checkSmsInfo() {
        initSmsIfo();
    }

    private void drawChar(Graphics graphics, char[] cArr, int i, int i2, int i3, int i4) {
        graphics.setColor(i4);
        graphics.drawChars(cArr, 0, cArr.length, i, i2, i3);
    }

    public static void drawCommand(Graphics graphics, String str, String str2) {
        if (!str.equals("")) {
            CWADraw.drawString(graphics, str, 0, getHeight(), 36, 16777215);
        }
        if (str2.equals("")) {
            return;
        }
        CWADraw.drawString(graphics, str2, getWidth(), getHeight(), 40, 16777215);
    }

    private void drawSceneNone(Graphics graphics) {
        int i = curSmsIntroIndex;
        while (i < smsIntro_pageRowNum + curSmsIntroIndex) {
            drawChar(graphics, smsIntro[i], getWidth() >> 1, ((getHeight() - ((smsIntro_pageRowNum + 1) * getFontHeight())) >> 1) + ((i - curSmsIntroIndex) * (getFontHeight() + 5)), 17, i < curRow ? 0 : 16776960);
            i++;
        }
    }

    private void drawSecondConfirm(Graphics graphics) {
        CWADraw.drawString(graphics, "金钱不足，是否免费领取金钱？", getWidth() >> 1, (getHeight() + getFontHeight()) >> 1, 33, 0);
    }

    public static Sms getInstance() {
        if (smsSend == null) {
            smsSend = new Sms();
        }
        return smsSend;
    }

    private static void getSmsCont() {
        switch (smsArray[smsArrayIndex]) {
            case 0:
                smsItemStr = new String[]{"婉青妹妹的命运将会如何？穿越的你又将面对怎样的冒险？ 剧情与关卡已全部免费解锁，美女神兽由你做主！"};
                break;
            case 1:
                smsItemStr = new String[]{"御剑飞行，提升移动速度100%，不遇敌人。本版本免费领取！"};
                break;
            case 2:
                smsItemStr = new String[]{"开启所有极品宝箱，内含终极极品套装！本版本免费领取！"};
                break;
            case 3:
                smsItemStr = new String[]{"包含离队角色，全体角色连升5级。本版本免费领取！"};
                break;
            case 4:
                smsItemStr = new String[]{"50000金钱+500星石+所有材料各一个+所有丹药各一个。本版本免费领取！"};
                break;
            case 5:
                smsItemStr = new String[]{"地覆丹，一颗便可直接消灭所有敌人！本版本免费领取！"};
                break;
            case 6:
                smsItemStr = new String[]{"还阳丹，一颗便可全体满血复活！本版本免费领取！"};
                break;
        }
        checkSmsInfo();
    }

    private static void initSmsIfo() {
        setSmsIntro((short) ((getWidth() / 3) << 1));
        initSmsIfo(smsItemStr[0].toCharArray());
        if (smsIntro_row < smsIntro_pageRowNum) {
            smsIntro_pageRowNum = smsIntro_row;
        }
    }

    private static void initSmsIfo(char[] cArr) {
        int i = 0;
        int i2 = 0;
        for (int i3 = 0; i3 < cArr.length; i3++) {
            i2++;
            if (i2 == widthLen || i3 == cArr.length - 1) {
                smsIntro[smsIntro_row] = new char[i3 - i];
                for (int i4 = 0; i4 < smsIntro[smsIntro_row].length; i4++) {
                    smsIntro[smsIntro_row][i4] = cArr[i + i4];
                }
                i2 = 0;
                i = i3;
                smsIntro_row = (byte) (smsIntro_row + 1);
            }
        }
        curRow = smsIntro_row;
    }

    public static void interSmsPage(int i) {
        smsPage = i;
        smsArrayIndex = 0;
        switch (smsPage) {
            case -7:
                smsArray = new byte[]{5};
                getSmsCont();
                break;
            case -6:
                isSecondConfirm = true;
                smsArray = new byte[]{4};
                getSmsCont();
                break;
            case -5:
                smsArray = new byte[1];
                getSmsCont();
                break;
            case -4:
                smsArray = new byte[]{2};
                getSmsCont();
                break;
            case -2:
                smsArray = new byte[]{6};
                getSmsCont();
                break;
            case -1:
                smsArray = new byte[]{1};
                getSmsCont();
                break;
            case 1:
                smsArray = new byte[]{1, 2, 3, 4};
                break;
        }
        GameManager.getInstance().setState((byte) 20);
        if (GameManager.getInstance().getPreState() != 20) {
            _persmsPage = GameManager.getInstance().getPreState();
        }
        if (smsPage != 1) {
            smsState = 0;
        }
    }

    private boolean isTouchSendUpdate() {
        for (int i = 0; i < smsArray.length; i++) {
            if (isTouchUp((getWidth() >> 1) - 70, ((((getHeight() - (smsArray.length * 60)) + 20) >> 1) + (i * 60)) - 10, 140, 40)) {
                CWAMusicEffect.playSoundEffect(3);
                smsArrayIndex = i;
                return true;
            }
        }
        return false;
    }

    private void sendNow() {
        // 纯单机版本：不再调用 MM/SMS 计费，直接发放奖励。
        shoppingSuccess();
    }

    private static void setSmsIntro(short s) {
        smsIntro_row = (byte) 0;
        smsIntro_pageRowNum = (byte) ((getHeight() - 50) / (getFontHeight() + 5));
        smsIntro_width = s;
    }

    private static void smsIntro_add(char[] cArr) {
        int i = 0;
        int fontWidth = getFontWidth() << 1;
        for (int i2 = 0; i2 < cArr.length; i2++) {
            fontWidth += getFont().charWidth(cArr[i2]);
            if (fontWidth >= smsIntro_width || i2 == cArr.length - 1) {
                smsIntro[smsIntro_row] = new char[i2 - i];
                for (int i3 = 0; i3 < smsIntro[smsIntro_row].length; i3++) {
                    smsIntro[smsIntro_row][i3] = cArr[i + i3];
                }
                fontWidth = getFontWidth() << 1;
                i = i2;
                smsIntro_row = (byte) (smsIntro_row + 1);
            }
        }
    }

    @Override // com.CWA2DAPI.CWACommon
    public boolean init() {
        return true;
    }

    @Override // com.CWA2DAPI.CWACommon
    public void release() {
    }

    @Override // com.CWA2DAPI.CWACommon
    public void render(Graphics graphics) {
        if (_persmsPage == 17) {
            GameManager.getInstance().drawRunFilm(graphics);
        } else if (_persmsPage == 10) {
            GameBattle.getInstance().render(graphics);
        } else {
            GameManager.getInstance().drawRunScene(graphics);
        }
        CWADraw.fillARGB(graphics, 0, 0, getWidth(), getHeight(), 0, 143);
        if (smsState == 99) {
            if (GameManager.getInstance().helpAboutBG == null) {
                GameManager.getInstance().helpAboutBG = CWAImageManager.getImg(42);
            }
            CWADraw.drawImage(graphics, GameManager.getInstance().helpAboutBG, 0, getWidth() >> 1, getHeight() >> 1, 3);
        } else {
            CWADraw.drawDialogBG(graphics, (getWidth() - ((getWidth() / 3) << 1)) >> 1, (getHeight() - ((smsIntro_pageRowNum + 1) * (getFontHeight() + 5))) >> 1, (getWidth() / 3) << 1, (getFontHeight() + 5) * (smsIntro_pageRowNum + 1), 255, 1);
            if (smsState != -1) {
                MenuUI.drawForward(graphics, ((getWidth() + ((getWidth() / 3) << 1)) >> 1) - 10, ((getHeight() + ((smsIntro_pageRowNum + 1) * (getFontHeight() + 5))) >> 1) - 10, 3);
            }
        }
        switch (smsState) {
            case -4:
                CWADraw.drawString(graphics, "此功能已经开启", getWidth() >> 1, (getHeight() >> 1) - CWACommon.getFontHeight(), 17, 16711680);
                CWADraw.drawString(graphics, "无需重复领取", getWidth() >> 1, getHeight() >> 1, 17, 16711680);
                break;
            case -3:
                CWADraw.drawString(graphics, "领取失败!", getWidth() >> 1, (getHeight() >> 1) - getFontHeight(), 17, 0);
                CWADraw.drawString(graphics, "请重试!", getWidth() >> 1, getHeight() >> 1, 17, 0);
                break;
            case -2:
                if (smsArray[smsArrayIndex] == 0 || smsArray[smsArrayIndex] == 1 || smsArray[smsArrayIndex] == 2) {
                    CWADraw.drawString(graphics, "领取成功!", getWidth() >> 1, (getHeight() >> 1) - (CWACommon.getFontHeight() * 2), 17, 65280);
                    CWADraw.drawString(graphics, "已保存数据", getWidth() >> 1, (getHeight() >> 1) - CWACommon.getFontHeight(), 17, 16711680);
                    CWADraw.drawString(graphics, "新游戏后,此功能", getWidth() >> 1, getHeight() >> 1, 17, 0);
                    CWADraw.drawString(graphics, "已永久解锁!", getWidth() >> 1, CWACommon.getFontHeight() + (getHeight() >> 1), 17, 0);
                } else {
                    CWADraw.drawString(graphics, "领取成功!", getWidth() >> 1, (getHeight() >> 1) - CWACommon.getFontHeight(), 17, 65280);
                    CWADraw.drawString(graphics, "已保存数据", getWidth() >> 1, getHeight() >> 1, 17, 16711680);
                }
                break;
            case -1:
                CWADraw.drawString(graphics, "正在领取...", getWidth() >> 1, getHeight() >> 1, 17, 0);
                break;
            case 0:
                if (isSecondConfirm) {
                    drawSecondConfirm(graphics);
                } else {
                    drawSceneNone(graphics);
                }
                break;
            case 99:
                for (int i = 0; i < smsArray.length; i++) {
                    MenuUI.getInstance().darwSysMenuUNCh(graphics, getWidth() >> 1, (((getHeight() - (smsArray.length * 60)) + 40) >> 1) + (i * 60), 3);
                    CWADraw.drawThickString(graphics, smsMenuStr[smsArray[i]], getWidth() >> 1, ((((getHeight() - (smsArray.length * 60)) + 40) >> 1) + (i * 60)) - (getFontHeight() >> 1), 17, 16777215, 0);
                }
                break;
        }
        MenuUI.drawReturn(graphics);
        Dialog.getInstance().drawDialog(graphics);
    }

    public void shoppingFailed() {
        smsState = -3;
    }

    /**
     * 免费版领取入口：原版由 MM 计费回调触发，现在直接发放。
     * 0/1/2 为一次性解锁内容，3~6 为可重复领取的消耗型道具。
     */
    public void shoppingSuccess() {
        smsState = -2;
        int id = smsArray[smsArrayIndex];
        if (id == 0 || id == 1 || id == 2) {
            if (smsIdIndex[id] > -99) {
                smsIdIndex[id] = -100;
                if (id == 1) {
                    HeroControl.flyClic = 0;
                }
            }
        } else if (id == 3) {
            for (int i = 0; i < 3; i++) {
                HeroControl.heroLv[i] = (short) (HeroControl.heroLv[i] + 5);
                HeroControl.updateHeroPro(i);
                HeroControl.setFullHpMp(i);
            }
        } else if (id == 4) {
            HeroControl.changeMoney(50000);
            HeroControl.changeFlintMoney(500);
            for (int i2 = 0; i2 < CWADataManager.gameItem[8].length; i2++) {
                HeroControl.addItem((short) (i2 + 800), (short) 1);
            }
            for (int i3 = 0; i3 < CWADataManager.gameItem[9].length; i3++) {
                HeroControl.addItem((short) (i3 + 900), (short) 1);
            }
        } else if (id == 6) {
            HeroControl.addItem((short) 823, (short) 2);
        } else if (id == 5) {
            HeroControl.addItem((short) 807, (short) 2);
        }
        if (id == 6 || id == 5) {
            return;
        }
        GameManager.getInstance().saveGameRMS();
    }

    @Override // com.CWA2DAPI.CWACommon
    public void update() {
        if (this.onListen) {
            getKey();
            if (Dialog.isDrawDialog) {
                Dialog.getInstance().keyDialog();
                return;
            }
            switch (smsState) {
                case -4:
                    if (isKeyDown(196640) || isTouchUp(((getWidth() + ((getWidth() / 3) << 1)) >> 1) - 35, ((getHeight() + ((smsIntro_pageRowNum + 1) * (getFontHeight() + 5))) >> 1) - 35, 50, 50) || isKeyDown(262144) || isTouchUp(getWidth() - 50, 0, 50, 50)) {
                        CWAMusicEffect.playSoundEffect(3);
                        smsState = 99;
                    }
                    break;
                case -3:
                    if (isKeyDown(131072) || isTouchUp(((getWidth() + ((getWidth() / 3) << 1)) >> 1) - 35, ((getHeight() + ((smsIntro_pageRowNum + 1) * (getFontHeight() + 5))) >> 1) - 35, 50, 50) || isKeyDown(262144) || isTouchUp(getWidth() - 50, 0, 50, 50)) {
                        CWAMusicEffect.playSoundEffect(5);
                        smsState = 99;
                        if (!this.returnUpdate) {
                            GameManager.getInstance().setState(_persmsPage);
                            if (smsArray[0] == 0) {
                                CWAEventScript.getInstance().runScript();
                            }
                        } else {
                            this.returnUpdate = false;
                        }
                    }
                    break;
                case -2:
                    if (isKeyDown(131072) || isTouchUp(getWidth() - 50, 0, 50, 50) || isTouchUp(((getWidth() + ((getWidth() / 3) << 1)) >> 1) - 35, ((getHeight() + ((smsIntro_pageRowNum + 1) * (getFontHeight() + 5))) >> 1) - 35, 50, 50)) {
                        CWAMusicEffect.playSoundEffect(4);
                        smsState = 99;
                        if (!this.returnUpdate) {
                            GameManager.getInstance().setState(_persmsPage);
                            if (smsArray[0] == 0) {
                                CWAEventScript.getInstance().runSceneScript();
                            } else if (smsArray[0] == 6) {
                                GameBattle.getInstance().initReliveHero();
                                HeroControl.removeItem(823, 1, -1);
                            } else if (smsArray[0] == 5) {
                                GameBattle.getInstance().initKill();
                            }
                        } else {
                            this.returnUpdate = false;
                        }
                    }
                    break;
                case 0:
                    if (isTouchDown((getWidth() - 40) >> 1, 0, 40, 20)) {
                        this.isTouchDown = 1;
                    } else if (isTouchDown((getWidth() - 40) >> 1, getHeight() - 20, 40, 20)) {
                        this.isTouchDown = 2;
                    } else if (isTouchDown(0, 0, getWidth(), getHeight())) {
                        this.touchDownY = getPressedY();
                        this.draggedY = curSmsIntroIndex;
                    } else if (smsIntro_pageRowNum < smsIntro_row && isTouchDragged(0, 0, getWidth(), getHeight())) {
                        curSmsIntroIndex = (byte) (this.draggedY + ((this.touchDownY - getDraggedY()) / getFontHeight()));
                        if (curSmsIntroIndex < 0) {
                            curSmsIntroIndex = (byte) 0;
                        }
                        if (curSmsIntroIndex > smsIntro_row - smsIntro_pageRowNum) {
                            curSmsIntroIndex = (byte) (smsIntro_row - smsIntro_pageRowNum);
                        }
                    } else {
                        if (isKeyDown(4096) || isKeyHold(4096) || this.isTouchDown == 1) {
                            if (smsIntro_pageRowNum < smsIntro_row && curSmsIntroIndex > 0) {
                                curSmsIntroIndex = (byte) (curSmsIntroIndex - 1);
                            }
                        } else if (isKeyDown(8192) || isKeyHold(8192) || this.isTouchDown == 2) {
                            if (smsIntro_pageRowNum < smsIntro_row && curSmsIntroIndex < smsIntro_row - smsIntro_pageRowNum) {
                                curSmsIntroIndex = (byte) (curSmsIntroIndex + 1);
                            }
                        } else if (isKeyDown(131072) || isTouchUp(((getWidth() + ((getWidth() / 3) << 1)) >> 1) - 35, ((getHeight() + ((smsIntro_pageRowNum + 1) * (getFontHeight() + 5))) >> 1) - 35, 50, 50)) {
                            CWAMusicEffect.playSoundEffect(4);
                            if (isSecondConfirm) {
                                isSecondConfirm = false;
                            } else {
                                sendNow();
                                curSmsIntroIndex = (byte) 0;
                            }
                        } else if (isKeyDown(262144) || isTouchUp(getWidth() - 50, 0, 50, 50)) {
                            CWAMusicEffect.playSoundEffect(5);
                            if (isSecondConfirm) {
                                isSecondConfirm = false;
                            }
                            curSmsIntroIndex = (byte) 0;
                            if (smsArray[0] == 0) {
                                GameManager.getInstance().setState(_persmsPage);
                                CWAEventScript.getInstance().runScript();
                            } else {
                                smsState = 99;
                                if (this.returnUpdate) {
                                    this.returnUpdate = false;
                                } else {
                                    GameManager.getInstance().setState(_persmsPage);
                                }
                            }
                        }
                        if (isTouchScreen()) {
                            this.isTouchDown = 0;
                            this.touchDownY = -1;
                            this.draggedY = -1;
                        }
                    }
                    break;
                case 99:
                    if (isKeyDown(4096)) {
                        smsArrayIndex--;
                        if (smsArrayIndex < 0) {
                            smsArrayIndex = smsArray.length - 1;
                        }
                    } else if (isKeyDown(8192)) {
                        smsArrayIndex++;
                        if (smsArrayIndex >= smsArray.length) {
                            smsArrayIndex = 0;
                        }
                    } else if (isKeyDown(196640) || isTouchSendUpdate()) {
                        getSmsCont();
                        this.returnUpdate = true;
                        if (smsArray[smsArrayIndex] == 1 && CWAEventScript.flySmsOn) {
                            Dialog.getInstance().initDialog((byte) 3, "功能未开启");
                            Dialog.getInstance().setGame(getInstance());
                        } else if (smsArray[smsArrayIndex] < 3) {
                            // 0~2 为一次性内容，免费版默认已解锁
                            smsState = -4;
                            smsIntro_pageRowNum = (byte) 2;
                        } else {
                            // 3~6 为消耗型道具，直接免费领取
                            shoppingSuccess();
                        }
                    } else if (isKeyDown(262144) || isTouchUp(590, 0, 50, 50)) {
                        CWAMusicEffect.playSoundEffect(5);
                        GameManager.getInstance().setState(_persmsPage);
                        this.returnUpdate = false;
                    }
                    break;
            }
        }
    }
}
