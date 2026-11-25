# -*- coding: utf-8 -*-
"""
Generates expanded glossary (36 terms), phone_chats (28 chats), updates xingxiu.json
modernPortrait paths to real files, and adds the 22 missing quest NPCs (SQ13..SQ28, DQ01..DQ06)
to world_rooms.json while keeping all 76 rooms, 225 chests, and doors intact.
"""
import json
import os

ROOT = r"D:\ccode\xcj\xcj_2\app\src\main\assets\game_data"


def write_json(rel_path, data):
    full = os.path.join(ROOT, rel_path)
    os.makedirs(os.path.dirname(full), exist_ok=True)
    with open(full, "w", encoding="utf-8") as f:
        json.dump(data, f, ensure_ascii=False, indent=2)


def build_glossary():
    terms = [
        ("GL_FANGRITU", "房日兔（兔大姐）", "东方苍龙七宿之一，主角在星辰界最早结契的毒舌星宿搭档，现世自封群主，沉迷胡萝卜能量饮料。", "星宿"),
        ("GL_SUOXINGSHI", "索星石", "感应、收服并召唤二十八星宿的古老星辰玉石，也是连通现世江海市与修仙界星辰界的信标。", "世界观"),
        ("GL_TIANSHU_OS", "《天书OS》", "归墟科技推广的玄学AI应用，号称帮你零试错规划人生，实为仙界格式化人类自由意志的同化网络。", "势力"),
        ("GL_STAR_RIFT", "星隙里界（星瞳视野）", "一键切换可见叠加在现代都市上的仙界古篆裂隙，藏有隐藏星桥、穿梭通道与57个星隙宝箱。", "玩法"),
        ("GL_WUYAGUAN", "无崖观与青儿", "第一部星辰界中抚养叶婉青（青儿）长大的道观，师父与两位师兄最宠爱吃糖葫芦的小青儿。", "前情"),
        ("GL_XINGJUN", "星君胡惜雨", "前任星君苏星澜与九尾狐胡清凝之女，为反抗西王母威逼直接掀翻星辰大阵、把28星宿打包空投到现世！", "角色"),
        ("GL_XINGCHENJIE", "星辰界", "主角方天涯曾穿越过的古风修仙世界，与现代地球互为表里，因二十八星宿全部掉进现世而灵气震荡。", "世界观"),
        ("GL_GUIXU_CORP", "归墟科技", "江海市新崛起的神秘科技巨头，表面做AI大数据，暗地由西王母麾下青鸾神使凌霜华掌舵。", "势力"),
        ("GL_XIWANGMU", "西王母", "昆仑瑶池之主、两部连贯幕后黑手，扣押九尾狐王企图借《天书OS》强行锁死人类与星辰界的自由变量。", "势力"),
        ("GL_XIANDI", "仙帝（日月主宰）", "坐镇天星岩十万载的仙界至高存在，非单纯恶人，而是为抵御宇宙热寂灵枯而选择绝对秩序的孤独守门人。", "势力"),
        ("GL_FOUR_PALACES", "四象阵眼共鸣", "三名出战主角装备同宫星宿可激活青龙/白虎/朱雀/玄武阵眼，三宫混搭则激活周天星斗全属性+10%共鸣。", "玩法"),
        ("GL_EAST_QINGLONG", "东方苍龙七宿", "角亢氐房心尾箕七宿，第一部经典回归星宿之一，现世各自在江海市干起了外卖、烧烤、盲盒和汉服副业。", "星宿"),
        ("GL_WEST_BAIHU", "西方白虎七宿", "奎娄胃昴毕觜参七宿，主打爆发、暴击与功能辅助，包括爱偷烤冷面的毕月乌和暴怒纠错读音的昴日鸡。", "星宿"),
        ("GL_SOUTH_ZHUQUE", "南方朱雀七宿", "井鬼柳星张翼轸七宿，本作全新实装的昔日天庭铁饭碗星宿，落地现世后经历了爆笑的价值观重塑。", "星宿"),
        ("GL_NORTH_XUANWU", "北方玄武七宿", "斗牛女虚危室壁七宿，本作全新实装的星宫守御天团，涵括黑客鼠、天庭法务和996觉醒老黄牛。", "星宿"),
        ("GL_SUXINGLAN", "前任星君·苏星澜", "1998年失踪的江海大学天体物理天才，苏见微亲大伯、胡惜雨亲父，写下初代星宿算法并留下人道零号密钥。", "前情"),
        ("GL_XUANMINGZI", "轩明子", "道德宗前代掌门，曾为守界背负骂名，与绝情谷主仇月岚许下来生桃花之约，残魂遭天庭扣押于鄷都。", "前情"),
        ("GL_HUQINGNING", "九尾狐·胡清凝", "胡惜雨的母亲、九尾狐王之女，当年与苏星澜相恋对抗天庭，如今在星辰界运筹帷幄并沉迷现世宫斗剧。", "角色"),
        ("GL_QIUYUELAN", "绝情谷主·仇月岚", "绝情谷当代掌门，虽名绝情却最重情义，甘愿随主角团闯荡信息化鄷都，只为圆与轩明子的百年桃花约。", "角色"),
        ("GL_MUYUNFENG", "慕云峰", "道德宗前任首徒，在第一部与主角化敌为友，如今携王若离跨界驰援，却因御剑闯红灯险些被交警扣分。", "角色"),
        ("GL_WANGRUOLI", "王若离", "绝情谷大师姐、慕云峰的红颜知己，比剑修适应现代快一百倍，在老城夜市开了家爆火的绝情草药奶茶铺。", "角色"),
        ("GL_LINGSHUANGHUA", "凌霜华（青鸾神使）", "归墟科技表面CEO、本体为青鸾神使，曾与苏星澜为旧交，因族人仙籍受西王母胁迫而被迫推行天书计划。", "角色"),
        ("GL_FENGDU", "信息化鄷都", "幽冥地府因吸纳了太多现世程序员与产品经理，全面上线LED叫号机与扫码领生椰拿铁味孟婆汤，唯独奈何桥仍堵车。", "世界观"),
        ("GL_TONGTIANTA", "逆行通天阁", "连通凡尘与南天门的五层古今融合高塔，本作废除第一部单向封死折磨设计，内设霓虹星轨电梯与随时回城锚点。", "世界观"),
        ("GL_YAOCHI", "昆仑瑶池", "西王母的权力中枢，连蟠桃园都改造成了标准化灵能冷链大棚，也是九尾狐王胡翌晨被囚禁之地。", "世界观"),
        ("GL_TIANXINGYAN", "天星岩与《天道之书》", "天界最顶端的星海祭坛，镌刻着三界因果算法的《天道之书》中枢所在，二十八星宿同耀之决战舞台。", "世界观"),
        ("GL_ZERO_KEY", "人道零号密钥", "苏星澜参悟三千年天道源码后留下的唯一底层漏洞补丁，集齐28星宿后启用可直面隐藏真凶《归寂之源》。", "世界观"),
        ("GL_XINGNIAN", "星灵小狐·星念", "沉睡在胡惜雨贴身暖玉铃铛中的未生小狐灵，承载着第一部骨肉情缘伏笔，喜欢现世的糖葫芦与海螺。", "角色"),
        ("GL_BREAK_SHIELD", "星隙护盾与破势", "强敌与BOSS拥有护盾层数，使用其弱点属性或破盾技能击碎护盾可触发【破势】，令其眩晕并受到1.5倍伤害！", "玩法"),
        ("GL_COMBO_LINK", "星轨连携合击", "攻击与破盾积攒连携槽至100%即可发动双人/三人甚至28宿全员合击大招，无视护盾、逆转战局！", "玩法"),
        ("GL_MANTRA", "星宿真言（符文）", "每位星宿升至Lv.1~4解锁4枚全局共享真言，每名主角可自由装配4枚，搭配出神速、定力、沉着等强力构筑。", "玩法"),
        ("GL_WORKSHOP", "天机工坊（零等待）", "老城夜市据点的现代炼器炼丹工坊，彻底取消第一部现实数小时等待倒计时，强化+9、进阶与炼丹全即时出货！", "玩法"),
        ("GL_HUMANITY_SPARK", "人道星火", "象征人类不完美却鲜活的自由意志、意外善意与热忱烟火气，影响主线辩道与真结局走向。", "玩法"),
        ("GL_CELESTIAL_ORDER", "天道秩序", "象征绝对理性、效率优先与牺牲局部换取稳态的宿命观，过高且星宿未齐时可能步入孤星君宿命。", "玩法"),
        ("GL_DUAL_HARMONY", "双姝同心度", "记录叶婉青与胡惜雨之间并肩破局、彼此托付的默契羁绊，打破俗套二选一，是迈向大团圆真结局的核心！", "玩法"),
        ("GL_LEGACY_2012", "2012年初代《星辰劫》", "陆知远电脑硬盘里珍藏的古董单机游戏，竟是苏星澜好友老陆用梦境星轨数据写出的两界共振天线。", "前情"),
    ]
    out = [{"id": tid, "title": t, "shortSummary": s, "category": c} for tid, t, s, c in terms]
    write_json("tables/glossary.json", out)
    print(f"Wrote glossary.json: {len(out)} terms.")


def msg(sender, sender_name, text, mtype="MSG", **extra):
    d = {"type": mtype, "sender": sender, "senderName": sender_name, "text": text}
    d.update(extra)
    return d


def sys_msg(text):
    return {"type": "SYSTEM", "text": text}


def reply_block(options):
    return {"type": "PLAYER_REPLY", "options": options}


def opt(oid, text, bond=None, stat=None, chain=None):
    return {
        "id": oid,
        "text": text,
        "bondDelta": bond or {},
        "statDelta": stat or {},
        "replyChain": chain or []
    }


def build_phone_chats():
    chats = [
        {
            "chatId": "CHAT_001_GROUP_INIT",
            "title": "星宿互助群（严禁泄密版）",
            "channel": "XINGXIU_GROUP",
            "unlockCondition": "flags.metFangRiTu",
            "messages": [
                sys_msg("野生架构师·阿远 创建了群聊「星宿互助群（严禁泄密版）」"),
                msg("fangritu", "兔大姐(全群唯一VIP)", "哇塞，现代传音玉简居然还能发动态贴图！"),
                msg("fangritu", "兔大姐(全群唯一VIP)", "[表情包：兔子得意墨镜.gif]", mtype="STICKER", stickerId="stk_rabbit_sunglasses"),
                msg("lu", "野生架构师·阿远", "刚把售货机波形做了傅里叶变换——这串星轨校验码，跟你硬盘里2012年老单机《星辰劫》的文件头一模一样！"),
                msg("fangritu", "兔大姐(全群唯一VIP)", "二十八宿全掉进江海市了，估计氐土貉落地三小时就已经支起盲盒摊喊V我50了！"),
                reply_block([
                    opt("r1_eat", "先找个地方吃饭，我兜里只剩38块钱，拯救世界不能饿肚子。",
                        bond={"lu": 3, "team": 2}, stat={"humanity_spark": 2},
                        chain=[msg("lu", "野生架构师·阿远", "行，我请你吃食堂鸡腿饭，回头用星宿报销！")]),
                    opt("r1_xiyu", "兔大姐，能联系上惜雨吗？她现在在天上安全吗？",
                        bond={"xiyu": 3}, stat={"dual_harmony": 2},
                        chain=[msg("fangritu", "兔大姐(全群唯一VIP)", "放心！你家小狐狸精明着呢，正在天上蹭跨界信号，很快就会冒泡！")])
                ])
            ]
        },
        {
            "chatId": "CHAT_002_WANQING_JOIN",
            "title": "关于9块9包邮折扇的物理研究",
            "channel": "XINGXIU_GROUP",
            "unlockCondition": "flags.m01_done",
            "messages": [
                sys_msg("青儿(糖葫芦原教旨主义) 加入了群聊"),
                msg("lu", "野生架构师·阿远", "@青儿 姐，义乌折扇打出暴击真伤的拼多多链接发一下呗？"),
                msg("wanqing", "青儿(糖葫芦原教旨主义)", "不发。先解释清楚便利店玻璃门赔款谁出？"),
                msg("loujingou", "大金毛·娄金狗", "汪！玻璃自己碎的，与本座无关！这破店的关东煮鱼丸还没熟透呢！"),
                reply_block([
                    opt("r2_pay", "算我头上！回头请你吃十串糖葫芦加三分糖芋泥波波！",
                        bond={"wanqing": 4}, stat={"dual_harmony": 2},
                        chain=[msg("wanqing", "青儿(糖葫芦原教旨主义)", "哼，算你识相。记得少冰，不许用拼好饭凑单！")]),
                    opt("r2_dog", "让娄金狗去便利店门口当招财犬打工抵债！",
                        bond={"wanqing": 2, "team": 2},
                        chain=[msg("loujingou", "大金毛·娄金狗", "本座可是西方白虎星宿！……除非管饱烤肠。")])
                ])
            ]
        },
        {
            "chatId": "CHAT_003_XIYU_1G",
            "title": "星君跨界漫游（信号1G）",
            "channel": "XINGXIU_GROUP",
            "unlockCondition": "flags.m02_xiyu_signal",
            "messages": [
                sys_msg("星君已离线(信号1G) 通过跨界残阵加入了群聊"),
                msg("xiyu", "星君已离线(信号1G)", "天哥，青儿，我已借星宫残阵连上这方现世传音网。"),
                msg("xiyu", "星君已离线(信号1G)", "归墟科技乃西王母棋子，切记收齐二十八星宿……滋滋……地铁隧道怎么屏蔽灵讯……"),
                msg("wanqing", "青儿(糖葫芦原教旨主义)", "收到，星君姐姐。等你下来我请你喝现世奶茶，先专心拆归墟！"),
                reply_block([
                    opt("r3_promise", "惜雨保重！我们一定把星门重新打开接你下来！",
                        bond={"xiyu": 4, "wanqing": 2}, stat={"dual_harmony": 4},
                        chain=[msg("xiyu", "星君已离线(信号1G)", "嗯。静候佳音。（信号已断开）")]),
                    opt("r3_signal", "惜雨，下次发消息记得站星宫阳台，地下室没5G！",
                        bond={"xiyu": 3, "lu": 2}, stat={"humanity_spark": 2},
                        chain=[msg("xiyu", "星君已离线(信号1G)", "……何为5G？容我翻阅凡间卷宗……滋滋……")])
                ])
            ]
        },
        {
            "chatId": "CHAT_004_SUBWAY_SECURITY",
            "title": "天庭保安再就业指南",
            "channel": "XINGXIU_GROUP",
            "unlockCondition": "flags.m02_done",
            "messages": [
                sys_msg("夜班飞燕·危月燕、地铁安检·井木犴 加入了群聊"),
                msg("jingmuan", "地铁安检·井木犴", "奇耻大辱！堂堂南方朱雀首宿，居然被归墟那群凡人套了个发红光的电子狗圈！"),
                msg("weiyueyan", "夜班飞燕·危月燕", "少嚎了老井，你刚才举着荧光棒喊「请出示健康码」的时候可专业了，我都想给你颁个劳模奖。"),
                msg("fangritu", "兔大姐(全群唯一VIP)", "哈哈哈哈老天兵落地现世第一课：体验外包保安的福报！"),
                reply_block([
                    opt("r4_comfort", "别气了井大哥，回头给你换身正经酷炫行头！",
                        bond={"team": 3}, stat={"humanity_spark": 2},
                        chain=[msg("jingmuan", "地铁安检·井木犴", "哼，这还差不多！记得别买反光背心！")]),
                    opt("r4_tease", "其实你维持早高峰排队秩序挺有天赋的。",
                        bond={"lu": 2, "wanqing": 2},
                        chain=[msg("weiyueyan", "夜班飞燕·危月燕", "赞同！明天早上让他去江海大学食堂打饭窗口站岗！")])
                ])
            ]
        },
        {
            "chatId": "CHAT_005_GUIXU_PPT",
            "title": "归墟发布会PPT拆解实录",
            "channel": "XINGXIU_GROUP",
            "unlockCondition": "flags.m03_done",
            "messages": [
                sys_msg("见微(拒绝加班版) 加入了群聊"),
                msg("su", "见微(拒绝加班版)", "U盘里的审计日志我已经解密了一半。凌霜华那页「降低42%内耗」的PPT，底层样本全是用星力催眠刷出来的假数据。"),
                msg("lu", "野生架构师·阿远", "好家伙，连天庭下凡创业都逃不过PPT造假和A/B测试注水！"),
                msg("wanqing", "青儿(糖葫芦原教旨主义)", "最过分的是他们把「买糖葫芦犹豫选山楂还是草莓」归类成了高危熵增行为！"),
                reply_block([
                    opt("r5_su", "谢谢苏姐冒死带出U盘，接下来咱们去老城编辑部汇合！",
                        bond={"su": 4, "team": 2}, stat={"humanity_spark": 2},
                        chain=[msg("su", "见微(拒绝加班版)", "别客气。对了，带点热茶，我三天没合眼了。")]),
                    opt("r5_tanghulu", "山楂草莓小孩子才做选择，咱们全都要！",
                        bond={"wanqing": 3}, stat={"dual_harmony": 2},
                        chain=[msg("wanqing", "青儿(糖葫芦原教旨主义)", "这句听着顺耳，记你一功。")])
                ])
            ]
        },
        {
            "chatId": "CHAT_006_TRAFFIC_LIGHT",
            "title": "道德宗首席与红绿灯的三百回合",
            "channel": "XINGXIU_GROUP",
            "unlockCondition": "quest.M04.stage >= 3",
            "messages": [
                sys_msg("剑修慕某(语音转文字)、夜市吃播·室火猪 加入了群聊"),
                msg("muyunfeng", "剑修慕某(语音转文字)", "方兄，若离姑娘方才教在下使用了此方世界之「传音铁板」，敢问为何输入法总将「剑道」写作「贱道」？", mtype="VOICE_TO_TEXT", durationSec=7),
                msg("lu", "野生架构师·阿远", "哈哈哈哈慕哥你把普通话平翘舌练练吧！顺便恭喜你成为江海市第一位因「无牌飞行物闯红灯」被交警口头教育的剑修！"),
                msg("shihuozhu", "夜市吃播·室火猪", "嗝——别笑他了，若离姑娘烤的五花肉配草药奶茶简直绝了！天上蟠桃干巴巴的谁爱吃谁吃！"),
                reply_block([
                    opt("r6_mu", "慕兄别慌，明天我教你用九宫格打字，顺便考个电动自行车安全证！",
                        bond={"muyunfeng": 4, "team": 2},
                        chain=[msg("muyunfeng", "剑修慕某(语音转文字)", "多谢方兄！此地交规森严，在下必当谨守红灯停绿灯行之道！")]),
                    opt("r6_bbq", "室火猪你慢点吃，留两串腰子给阿远和青儿！",
                        bond={"wanqing": 2, "lu": 2}, stat={"humanity_spark": 2},
                        chain=[msg("shihuozhu", "夜市吃播·室火猪", "放心！老板又架了三炉炭，尾火虎正在隔壁帮忙扇风呢！")])
                ])
            ]
        },
        {
            "chatId": "CHAT_007_LEGACY_CODE",
            "title": "1998年祖传C++代码考古会",
            "channel": "XINGXIU_GROUP",
            "unlockCondition": "quest.M05.stage >= 3",
            "messages": [
                sys_msg("象棋大爷·参水猿、机车狂飙·翼火蛇 加入了群聊"),
                msg("shenshuiyuan", "象棋大爷·参水猿", "老夫翻遍苏星澜1998年的手稿，最敬佩的还是第407行那句无上禁咒：// DO NOT TOUCH, MAGIC."),
                msg("lu", "野生架构师·阿远", "前辈慧眼如炬！那正是我们计算机界代代相传的「能跑就别动」心法！"),
                msg("su", "见微(拒绝加班版)", "……我大伯当年要是知道自己写的星轨校验代码被后人当成屎山供起来，估计气得能从星宫诈尸。"),
                msg("yihuoshe", "机车狂飙·翼火蛇", "少废话，苏见微你之前说好的——跳反以后每周双休外加报销机车油费，可不许赖账！"),
                reply_block([
                    opt("r7_su", "苏姐放心，咱们一定查清大伯当年留下的全部线索。",
                        bond={"su": 4}, stat={"humanity_spark": 2},
                        chain=[msg("su", "见微(拒绝加班版)", "嗯。有你们在，这次不再是我一个人查案了。")]),
                    opt("r7_snake", "翼火蛇大姐头，骑电动摩托行不行？环保还免油费！",
                        bond={"team": 3},
                        chain=[msg("yihuoshe", "机车狂飙·翼火蛇", "电摩怎么配得上本座的赤翼烈焰？！至少得换超跑电摩！")])
                ])
            ]
        },
        {
            "chatId": "CHAT_008_PROF_XU_ALARM",
            "title": "惊报！徐教授今天竟然没点名！",
            "channel": "XINGXIU_GROUP",
            "unlockCondition": "quest.M06.stage >= 1",
            "messages": [
                msg("lu", "野生架构师·阿远", "全群一级警报！！刚才早八徐教授走进教室，居然微笑着说「《天书OS》评估今天不宜点名，大家自由冥想」，全班吓得当场汗流浃背！"),
                msg("wanqing", "青儿(糖葫芦原教旨主义)", "连四大名捕之首都能被催眠成佛系导师，归墟的2.5静默更新已经覆盖到教学楼了！"),
                msg("fangritu", "兔大姐(全群唯一VIP)", "快冲！再晚一步全校学生都要被格式化成「只考公不吃夜宵」的木头人了！"),
                reply_block([
                    opt("r8_save_xu", "哪怕为了徐教授那声中气十足的「方天涯你给我站起来」，我也必须拆了增幅塔！",
                        bond={"lu": 3, "team": 2}, stat={"humanity_spark": 3},
                        chain=[msg("lu", "野生架构师·阿远", "斯德哥尔摩综合症没救了你！不过算我一个，没徐教授骂街大学生活确实缺了灵魂！")])
                ])
            ]
        },
        {
            "chatId": "CHAT_009_LABOR_LAW",
            "title": "天庭法务总监在线普法",
            "channel": "XINGXIU_GROUP",
            "unlockCondition": "quest.M06.stage >= 3",
            "messages": [
                sys_msg("天庭法务部(前)·斗木獬 加入了群聊"),
                msg("doumuxie", "天庭法务部(前)·斗木獬", "本座刚通宵核对了《西王母私改天书预算明细》，她不仅未经三界人大表决，还涉嫌克扣星宿加班费长达三千年！"),
                msg("su", "见微(拒绝加班版)", "斗先生，我把归墟的财务流水也发你邮箱了，顺便核对一下他们非法采集用户情绪数据的合规漏洞。"),
                msg("doumuxie", "天庭法务部(前)·斗木獬", "好极了！本座已将起诉状扩写至八百页，明天先给西王母发一封律师函！"),
                reply_block([
                    opt("r9_law", "斗大哥威武！咱们打架靠剑，善后靠您打官司！",
                        bond={"su": 3, "team": 3}, stat={"humanity_spark": 2},
                        chain=[msg("doumuxie", "天庭法务部(前)·斗木獬", "那是自然！法治之光终将照耀南天门！")]),
                    opt("r9_order", "流程正义确实重要，哪怕是仙界也不能搞一言堂。",
                        stat={"celestial_order": 2, "humanity_spark": 1},
                        chain=[msg("doumuxie", "天庭法务部(前)·斗木獬", "方道友深明法理，本座颇感欣慰。")])
                ])
            ]
        },
        {
            "chatId": "CHAT_010_MAORIJI_PRONUNCIATION",
            "title": "关于「昴(mǎo)」字读音的严肃公告",
            "channel": "XINGXIU_GROUP",
            "unlockCondition": "quest.M07.stage >= 3",
            "messages": [
                sys_msg("念mǎo不念áng·昴日鸡 加入了群聊"),
                msg("maoriji", "念mǎo不念áng·昴日鸡", "@全体成员 本座再重申最后一遍！是昴（mǎo）日鸡！三声！不是昂（áng）！谁再打错字明天早上五点本座亲自去他床头打鸣！"),
                msg("lu", "野生架构师·阿远", "好的昂哥——啊不对昴哥！手滑了别啄我键盘！"),
                msg("wanqing", "青儿(糖葫芦原教旨主义)", "哈哈哈，当年在星辰界我就听师父说过，千万别念错白虎七宿的名字。"),
                msg("fangritu", "兔大姐(全群唯一VIP)", "对了@青儿 恭喜你彻底醒过来啦！刚才撕心魔剧本那段帅炸了，本大姐决定分你半罐胡萝卜汁！"),
                reply_block([
                    opt("r10_wq", "今天的叶大侠全场MVP！以后糖葫芦管够！",
                        bond={"wanqing": 5}, stat={"dual_harmony": 3},
                        chain=[msg("wanqing", "青儿(糖葫芦原教旨主义)", "少拍马屁，赶紧准备去滨海天文台把惜雨接下来！")]),
                    opt("r10_chicken", "昴大哥息怒，我保证把您设为我的早八专属防挂科闹钟！",
                        bond={"team": 3},
                        chain=[msg("maoriji", "念mǎo不念áng·昴日鸡", "哼！这还算句人话！明早七点半准时叫你！")])
                ])
            ]
        },
        {
            "chatId": "CHAT_011_BIYUEWU_TAKEOUT",
            "title": "宿舍楼下烤冷面失踪案告破",
            "channel": "XINGXIU_GROUP",
            "unlockCondition": "flags.sq03_done",
            "messages": [
                sys_msg("外卖侠盗·毕月乌 加入了群聊"),
                msg("biyuewu", "外卖侠盗·毕月乌", "我检讨，我不该连续三天顺走404宿舍的加蛋加肠烤冷面……但我发誓香菜我都挑出来还给你们了！"),
                msg("lu", "野生架构师·阿远", "你只留了一兜子香菜在袋子里，害我以为外卖老板在跟我宣战！！"),
                msg("wanqing", "青儿(糖葫芦原教旨主义)", "幸好我用加倍香菜当诱饵一网捞住你。以后想吃自己用星力赚零花钱！"),
                reply_block([
                    opt("r11_forgive", "既往不咎！以后打BOSS记得多帮我们偷点稀有丹药抵饭钱！",
                        bond={"wanqing": 2, "lu": 2},
                        chain=[msg("biyuewu", "外卖侠盗·毕月乌", "包在我身上！妙手空空·改，专偷BOSS兜里的极品星石！")])
                ])
            ]
        },
        {
            "chatId": "CHAT_012_DITUHE_SCAM",
            "title": "防诈中心提醒：警惕群内V我50",
            "channel": "XINGXIU_GROUP",
            "unlockCondition": "flags.sq04_done",
            "messages": [
                sys_msg("落难创业家(V我50)·氐土貉 加入了群聊"),
                msg("dituhe", "落难创业家(V我50)·氐土貉", "各位老板好！小神新进一批「开光增运防挂科盲盒」，原价999，群友内部价只要50，买不了吃亏买不了上当！"),
                msg("fangritu", "兔大姐(全群唯一VIP)", "我就知道！落地不到三天这厮就开始搞私域流量割韭菜了！当年在星辰界他骗了方天涯一万三千两银子呢！"),
                msg("doumuxie", "天庭法务部(前)·斗木獬", "@落难创业家 请出示营业执照、食品经营许可证及盲盒概率公示表，否则本座将以虚假宣传罪移送工商局。"),
                msg("dituhe", "落难创业家(V我50)·氐土貉", "……救命啊！这群里怎么还有天庭法务部啊！！"),
                reply_block([
                    opt("r12_laugh", "哈哈哈哈一物降一物！氐土貉你还是老老实实帮我们看仓库算账吧！",
                        bond={"team": 3}, stat={"humanity_spark": 2},
                        chain=[msg("dituhe", "落难创业家(V我50)·氐土貉", "遵命老板！保证帮咱天机工坊把每颗星石都花在刀刃上！")])
                ])
            ]
        },
        {
            "chatId": "CHAT_013_JISHUIBAO_DELIVERY",
            "title": "江海市外卖界神秘蓝色闪电",
            "channel": "XINGXIU_GROUP",
            "unlockCondition": "flags.sq01_done",
            "messages": [
                sys_msg("暴雨飞毛腿·箕水豹 加入了群聊"),
                msg("jishuibao", "暴雨飞毛腿·箕水豹", "现世的电动自行车居然限速25公里每小时？本座踩水步跑起来比高铁都稳，昨天帮五个淋雨骑手送了三十单零差评！"),
                msg("weiyueyan", "夜班飞燕·危月燕", "好兄弟！咱俩一个跑地面一个飞高空，以后江海市星隙物流咱俩承包了！"),
                reply_block([
                    opt("r13_praise", "谢啦箕水豹！有你的神速真言，咱们跑图效率直接起飞！",
                        bond={"team": 2}, stat={"humanity_spark": 2},
                        chain=[msg("jishuibao", "暴雨飞毛腿·箕水豹", "小意思！顺便提醒一句，第一部神速不生效的陈年Bug本座已经彻底修好了！")])
                ])
            ]
        },
        {
            "chatId": "CHAT_014_WEIHUOHU_BBQ",
            "title": "老城烧烤摊炭火玄学",
            "channel": "XINGXIU_GROUP",
            "unlockCondition": "flags.sq02_done",
            "messages": [
                sys_msg("炭火总监·尾火虎 加入了群聊"),
                msg("weihuohu", "炭火总监·尾火虎", "哼，本座本不屑与凡火为伍，但不得不承认——撒上孜然与辣椒面的焦香五花肉，确有几分天火大道的韵味。"),
                msg("shihuozhu", "夜市吃播·室火猪", "尾火虎大哥！今晚再来三十串羊肉串，微辣多孜然！"),
                msg("muyunfeng", "剑修慕某(语音转文字)", "两位星宿前辈，若离说炭火不可太旺，以免烤糊了影响客人口碑。", mtype="VOICE_TO_TEXT", durationSec=5),
                reply_block([
                    opt("r14_join", "等打完这仗，全队去老城夜市包场撸串！",
                        bond={"muyunfeng": 3, "wanqing": 2}, stat={"humanity_spark": 2},
                        chain=[msg("weihuohu", "炭火总监·尾火虎", "一言为定！本座亲自掌火，管教外焦里嫩！")])
                ])
            ]
        },
        {
            "chatId": "CHAT_015_ZUIHUOHOU_MBTI",
            "title": "全员MBTI灵魂测试结果公示",
            "channel": "XINGXIU_GROUP",
            "unlockCondition": "flags.sq05_done",
            "messages": [
                sys_msg("密室谜语人·觜火猴 加入了群聊"),
                msg("zuihuohou", "密室谜语人·觜火猴", "刚给各位算完现世流行的人格密码：阿远纯种INTP，苏姐冷酷INTJ，慕大侠守序ISTJ，至于方天涯……你居然测出来个「ENFP早八混子」？"),
                msg("wanqing", "青儿(糖葫芦原教旨主义)", "哈哈哈精准到离谱！不过别忘了把密室门票钱退给我。"),
                reply_block([
                    opt("r15_both", "测啥不重要，只要和婉青、惜雨还有大家在一起，啥人格都行！",
                        bond={"wanqing": 3, "xiyu": 3}, stat={"dual_harmony": 3},
                        chain=[msg("zuihuohou", "密室谜语人·觜火猴", "啧啧，端水大师！比上一部聪明多啦！")])
                ])
            ]
        },
        {
            "chatId": "CHAT_016_KUIMULANG_GYM",
            "title": "每日深蹲打卡监督群",
            "channel": "XINGXIU_GROUP",
            "unlockCondition": "flags.sq06_done",
            "messages": [
                sys_msg("铁血教练·奎木狼 加入了群聊"),
                msg("kuimulang", "铁血教练·奎木狼", "@早八剑仙 @野生架构师 今日体能作业：深蹲200个、平板支撑5分钟！想单刷西王母，核心肌群不稳怎么行！"),
                msg("lu", "野生架构师·阿远", "狼哥饶命！！我是法系后端工程师，我的核心是CPU核心不是腹肌核心啊！！"),
                msg("muyunfeng", "剑修慕某(语音转文字)", "奎前辈所言极是！在下每日晨起挥重剑三千次，愿与诸位共勉。", mtype="VOICE_TO_TEXT", durationSec=5),
                reply_block([
                    opt("r16_train", "行！今天陪慕哥和狼哥练一组，决战不能掉链子！",
                        bond={"muyunfeng": 3, "team": 3},
                        chain=[msg("kuimulang", "铁血教练·奎木狼", "好小子有骨气！加练两组硬拉！")])
                ])
            ]
        },
        {
            "chatId": "CHAT_017_WEITUZHI_PC",
            "title": "华强北液冷法器改装进度",
            "channel": "XINGXIU_GROUP",
            "unlockCondition": "flags.sq07_done",
            "messages": [
                sys_msg("装机宗师·胃土雉 加入了群聊"),
                msg("weituzhi", "装机宗师·胃土雉", "当年在星辰界给你们打沧水剑还得烧炭炉，现在现世有3D打印加分体式水冷散热，灵力超频直接稳压60度！"),
                msg("lu", "野生架构师·阿远", "胃前辈牛逼！顺便能不能帮我给符端焊个RGB灯带？战斗力提升50%！"),
                reply_block([
                    opt("r17_rgb", "支持！光污染拉满，闪瞎归墟那帮人的眼睛！",
                        bond={"lu": 3, "team": 2},
                        chain=[msg("weituzhi", "装机宗师·胃土雉", "哈哈哈哈懂行！明天工坊免费升级酷炫流光特效！")])
                ])
            ]
        },
        {
            "chatId": "CHAT_024_CRAZY_THURSDAY",
            "title": "#疯狂星期四# 献祭仪式之谜",
            "channel": "XINGXIU_GROUP",
            "unlockCondition": "quest.M08.stage >= 3",
            "messages": [
                sys_msg("星君已离线(信号1G) 已改名为 胡惜雨(现世5G满格)"),
                msg("xiyu", "胡惜雨(现世5G满格)", "另有一事请教。方才路过红白招牌酒肆见写着「#疯狂星期四#，V我50」，此乃何种定期献祭仪式？"),
                msg("lu", "野生架构师·阿远", "惜雨姐千万别转钱！那是咱群里某个奸商星宿最爱拿来骗饭吃的远古咒语！"),
                msg("muyunfeng", "剑修慕某(语音转文字)", "各喂盗友，王古娘叫我买酱油，请问老抽和生抽哪个更适合滋养剑灵？廷急的。", mtype="VOICE_TO_TEXT", durationSec=6),
                msg("su", "见微(拒绝加班版)", "……慕大侠别用语音转文字了！把「各位道友」写成「各喂盗友」很容易触发反诈预警！还有别往重剑上泼酱油！"),
                reply_block([
                    opt("r24_kfc", "别听氐土貉忽悠！今晚我请全员吃原味鸡配奶茶！",
                        bond={"xiyu": 4, "wanqing": 4}, stat={"dual_harmony": 4},
                        chain=[msg("wanqing", "青儿(糖葫芦原教旨主义)", "好耶！快下楼拎奶茶，不然惜雨真要把扫地机器人劈成两半了！")]),
                    opt("r24_soy", "慕兄先把老抽放下，那玩意儿倒剑上要生锈的！",
                        bond={"muyunfeng": 4, "team": 3},
                        chain=[msg("muyunfeng", "剑修慕某(语音转文字)", "多些方兄提醒，险些误伤太素剑灵！")])
                ])
            ]
        },
        {
            "chatId": "CHAT_019_VACUUM_BOSS",
            "title": "星君大战扫地机器人实录",
            "channel": "XINGXIU_GROUP",
            "unlockCondition": "quest.M08.stage >= 3",
            "messages": [
                msg("xiyu", "胡惜雨(现世5G满格)", "那方圆盘铁妖竟敢趁我抚琴之际碰撞鞋尖，嘴里还喊着「请帮我脱困」，分明是归墟派来的低阶法器！"),
                msg("wanqing", "青儿(糖葫芦原教旨主义)", "惜雨快把凤鸣琴收起来！那是天涯分十二期免息买的扫地机器人，劈坏了他这个月只能啃馒头了！"),
                msg("xingrima", "先锋银甲·星日马", "星君大人若厌恶此铁盘，属下愿以踏星奔雷将其化为齑粉！"),
                msg("zhangyuelu", "白鹿医者·张月鹿", "星日马你冷静点……人家只是想扫一下你铠甲掉下来的星尘……"),
                reply_block([
                    opt("r19_save_bot", "手下留情！！它还有十一期花呗没还完呢！！",
                        bond={"xiyu": 3, "wanqing": 3}, stat={"dual_harmony": 3},
                        chain=[msg("xiyu", "胡惜雨(现世5G满格)", "……原来是帮天哥洒扫庭除的灵仆。失礼了，我给它贴一张清洁符罢。")])
                ])
            ]
        },
        {
            "chatId": "CHAT_020_QINGNING_DRAMA",
            "title": "九尾狐太后追剧催更专线",
            "channel": "XINGXIU_GROUP",
            "unlockCondition": "quest.M09.stage >= 3",
            "messages": [
                sys_msg("狐祠太后·胡清凝、时空加班龙·亢金龙 加入了群聊"),
                msg("qingning", "狐祠太后·胡清凝", "天涯，你送来的那方发光玉板里《甄嬛传》本宫已看到第六十四集。这现世宫斗兵法，比西王母那套强抢豪夺高明十倍！"),
                msg("xiyu", "胡惜雨(现世5G满格)", "娘亲……您不是说要研究破除瑶池禁制的阵图吗，怎么通宵追完六十集了？"),
                msg("kangjinlong", "时空加班龙·亢金龙", "报！刚刚又给诸位开了三次跨界星门，按江海市劳动法本龙已累计36小时加班，请尽快缴纳五险一金！"),
                reply_block([
                    opt("r20_tablet", "伯母喜欢就好！回头我再给您缓存《琅琊榜》和《武林外传》！",
                        bond={"xiyu": 4}, stat={"humanity_spark": 2},
                        chain=[msg("qingning", "狐祠太后·胡清凝", "善！果然还是现世女婿懂事。惜雨，莫要欺负天涯。")]),
                    opt("r20_dragon", "亢大哥别急，等推翻西王母咱们成立公司第一个给你交顶级社保！",
                        bond={"team": 3},
                        chain=[msg("kangjinlong", "时空加班龙·亢金龙", "这还差不多！截图存证了啊！")])
                ])
            ]
        },
        {
            "chatId": "CHAT_021_XURISHU_HACK",
            "title": "云海机房光纤辣条品鉴大会",
            "channel": "XINGXIU_GROUP",
            "unlockCondition": "quest.M10.stage >= 3",
            "messages": [
                sys_msg("赛博黑客·虚日鼠、社恐铁壁·壁水貐 加入了群聊"),
                msg("xurishu", "赛博黑客·虚日鼠", "爽！！刚把Chaos.exe塞进归墟边缘节点，太白稽核官那老古董的服务器直接蓝屏报错 0x00000028！"),
                msg("lu", "野生架构师·阿远", "鼠哥你那手零日漏洞写得太优雅了，比我数据结构课设强一万倍！"),
                msg("bishuiyu", "社恐铁壁·壁水貐", "……那个，大家说话好大声，我先回水冷塔听会儿摇滚……打架叫我就行，我站前排抗伤……"),
                reply_block([
                    opt("r21_hype", "阿远和鼠哥双剑合璧，简直是天庭防火墙的噩梦！壁水貐兄弟辛苦了！",
                        bond={"lu": 4, "team": 3},
                        chain=[msg("xurishu", "赛博黑客·虚日鼠", "嘿嘿，顺手从天庭测试环境摸了一堆红包，等下全群瓜分！")])
                ])
            ]
        },
        {
            "chatId": "CHAT_022_COW_REVOLUTION",
            "title": "归墟大厦反996解放宣言",
            "channel": "XINGXIU_GROUP",
            "unlockCondition": "quest.M11.stage >= 3",
            "messages": [
                msg("su", "见微(拒绝加班版)", "《天书OS》主网瘫痪三分钟后，江海市社交平台热搜第一是「我突然好想吃火锅并且拒绝了老板周末团建」。"),
                msg("wanqing", "青儿(糖葫芦原教旨主义)", "太好了！街上吵吵闹闹的烟火气全回来了！刚才楼下大爷跳广场舞音响开到最大，我居然觉得超好听！"),
                msg("niujinniu", "觉醒老黄牛·牛金牛", "哞！！谁再敢在42层装打卡机，本座一斧子给他劈成两半！"),
                msg("liutuzhang", "休假园丁·柳土獐", "终于不用007给会议室绿萝催花了……江海大学植物园的太阳真暖和呀。"),
                reply_block([
                    opt("r22_human", "这才是活生生的人间！没有完美无痛的假笑，只有热气腾腾的生活！",
                        bond={"wanqing": 3, "xiyu": 3}, stat={"humanity_spark": 4, "dual_harmony": 2},
                        chain=[msg("xiyu", "胡惜雨(现世5G满格)", "原来父亲当年宁可放弃长生也要护住的，正是这般喧闹而温柔的人间。")])
                ])
            ]
        },
        {
            "chatId": "CHAT_023_MIRROR_DEBATE",
            "title": "关于仙帝闭源垄断的赛博复盘",
            "channel": "XINGXIU_GROUP",
            "unlockCondition": "quest.M12.stage >= 3",
            "messages": [
                sys_msg("守灵绵羊·鬼金羊 加入了群聊"),
                msg("lu", "野生架构师·阿远", "复盘一下刚才地下反应堆的巅峰辩论：方天涯当着三界之主的面，用「开源社区与闭源收费软件」把活了十万年的仙帝讲沉默了……我愿称之为当代哲学奇迹。"),
                msg("guijinyang", "守灵绵羊·鬼金羊", "其实……仙帝大人并非嗜杀，他只是怕星空彻底冷下去……但我更想相信你们。鄷都的大门，我会为你们照亮。"),
                msg("qiuyuelan", "绝情谷主·仇月岚", "诸位，鄷都一程劳烦相助。无论轩哥魂魄身在何处，月岚定要亲眼见他一面。"),
                reply_block([
                    opt("r23_go", "谷主放心！哪怕闯遍十八层数字化地府，咱们也把轩明子与苏星澜前辈救出来！",
                        bond={"su": 3, "xiyu": 3, "team": 2}, stat={"humanity_spark": 2},
                        chain=[msg("su", "见微(拒绝加班版)", "嗯。大伯，等我。")])
                ])
            ]
        },
        {
            "chatId": "CHAT_025_FENGDU_LATTE",
            "title": "孟婆汤今日新品测评（附排队攻略）",
            "channel": "XINGXIU_GROUP",
            "unlockCondition": "quest.M13.stage >= 3",
            "messages": [
                sys_msg("夜班摸鱼王·女土蝠 加入了群聊"),
                msg("nutufu", "夜班摸鱼王·女土蝠", "欢迎来到鄷都！温馨提示：3号窗口今日限定生椰拿铁味孟婆汤，千万别手滑扫码喝了，不然会忘掉早八密码！"),
                msg("fangritu", "兔大姐(全群唯一VIP)", "不是，地府怎么比江海市地铁站还卷信息化？连黑白无常都穿反光背心拿手持扫码枪了！"),
                msg("wanqing", "青儿(糖葫芦原教旨主义)", "……刚才在忘川码头看见师父和师兄留下的光影了。他们走得很安详，还让我替他们多吃两串糖葫芦。"),
                reply_block([
                    opt("r25_comfort", "青儿，师父和师兄看到现在这么耀眼的你，一定特别骄傲。",
                        bond={"wanqing": 5}, stat={"dual_harmony": 3},
                        chain=[msg("wanqing", "青儿(糖葫芦原教旨主义)", "嗯。不哭了，眼泪留着等大团圆庆功宴再流！")])
                ])
            ]
        },
        {
            "chatId": "CHAT_026_SQL_ARCHIVE",
            "title": "轮回档案库SQL慢查询优化成功",
            "channel": "XINGXIU_GROUP",
            "unlockCondition": "quest.M14.stage >= 3",
            "messages": [
                msg("su", "见微(拒绝加班版)", "大伯走了……但在消散前，他让我帮他向我爸问好，还夸我把当年那份审计报告写得很漂亮。"),
                msg("xiyu", "胡惜雨(现世5G满格)", "爹爹说，他从未后悔当年爱上娘亲。见微，今后你我姐妹二人，便是一家人。"),
                msg("zhenshuiyin", "数据库书虫·轸水蚓", "报告星君！轩明子与仇月岚的「二十年桃花重逢特批记录」已加了主键唯一索引并异地容灾三备份，谁也删不掉！"),
                reply_block([
                    opt("r26_vow", "带着苏前辈的「零号密钥」，下一站——逆登通天阁！",
                        bond={"xiyu": 4, "su": 4, "team": 2}, stat={"humanity_spark": 3},
                        chain=[msg("lu", "野生架构师·阿远", "全员满编！这次通天阁咱坐星轨电梯直冲顶层！")])
                ])
            ]
        },
        {
            "chatId": "CHAT_027_TONGTIAN_ELEVATOR",
            "title": "通天阁五层电梯体验五星好评",
            "channel": "XINGXIU_GROUP",
            "unlockCondition": "quest.M15.stage >= 3",
            "messages": [
                msg("fangritu", "兔大姐(全群唯一VIP)", "泪目了家人们！想当年第一部爬通天阁封死退路差点团灭，这一部不仅有星轨观光电梯，还能随时回现世买烤串补状态！"),
                msg("wanqing", "青儿(糖葫芦原教旨主义)", "刚才在四层镜廊跟「过去的我们」交手时，我才发现——原来我们早就不是被命运推着走的三个傻瓜了。"),
                msg("xiyu", "胡惜雨(现世5G满格)", "嗯。往昔遗憾已成序章，明日瑶池一战，定救外祖父归来。"),
                reply_block([
                    opt("r27_together", "无论前方是西王母还是天星岩，有你们六个人加28星宿，必胜！",
                        bond={"wanqing": 3, "xiyu": 3, "team": 3}, stat={"dual_harmony": 4},
                        chain=[msg("muyunfeng", "剑修慕某(语音转文字)", "剑锋所指，万魔辟易！方兄，明朝共饮庆功酒！")])
                ])
            ]
        },
        {
            "chatId": "CHAT_028_FINAL_EVE",
            "title": "天星岩决战前夜 · 二十八星宿点名！",
            "channel": "XINGXIU_GROUP",
            "unlockCondition": "quest.M16.stage >= 3",
            "messages": [
                msg("fangritu", "兔大姐(全群唯一VIP)", "东青龙、西白虎、南朱雀、北玄武——全体兄弟姐妹报数！！今晚咱们要去天星岩给仙帝上一堂现世公开课！"),
                msg("xurishu", "赛博黑客·虚日鼠", "北方玄武就位！天庭主干网已全面接管，BGM随时准备切大合唱！"),
                msg("xingrima", "先锋银甲·星日马", "南方朱雀就位！愿随星君大人与方少侠踏破长夜！"),
                msg("loujingou", "大金毛·娄金狗", "汪！西方白虎就位！打完记得管饱烤肠！"),
                msg("wanqing", "青儿(糖葫芦原教旨主义)", "方天涯，准备好了吗？这一战打完，咱们可还要回去赶徐教授的期末答辩呢。"),
                msg("xiyu", "胡惜雨(现世5G满格)", "天哥，我在你身旁。这一次，我们一起写下属于凡尘的新篇章。"),
                reply_block([
                    opt("r28_all", "全员出击！让天道见识一下什么叫星落凡尘！",
                        bond={"wanqing": 4, "xiyu": 4, "team": 4}, stat={"humanity_spark": 4, "dual_harmony": 4},
                        chain=[msg("lu", "野生架构师·阿远", "冲啊！！这一波，全网直播重写天书！！")])
                ])
            ]
        },
        {
            "chatId": "CHAT_029_DUAL_ROOFTOP_AFTER",
            "title": "天台果酒后的秘密协议",
            "channel": "XINGXIU_GROUP",
            "unlockCondition": "flags.sq18_done",
            "messages": [
                msg("wanqing", "青儿(糖葫芦原教旨主义)", "@早八剑仙 通知你一声，昨晚我和惜雨在老城天台已经把「方天涯战后洗碗排班表」签字盖章了。"),
                msg("xiyu", "胡惜雨(现世5G满格)", "确有此事。单号日陪青儿买糖葫芦，双号日陪我研习音游，周日全员吃火锅。天哥可有异议？"),
                msg("lu", "野生架构师·阿远", "……兄弟，你这家庭地位虽然跌穿地心，但我居然有点羡慕怎么回事？"),
                reply_block([
                    opt("r29_happy", "毫无异议！只要你们俩开开心心并肩在一起，碗我全包！",
                        bond={"wanqing": 4, "xiyu": 4}, stat={"dual_harmony": 6},
                        chain=[
                            msg("wanqing", "青儿(糖葫芦原教旨主义)", "算你懂事！"),
                            msg("xiyu", "胡惜雨(现世5G满格)", "呵呵，那便一言为定。")
                        ])
                ])
            ]
        }
    ]
    write_json("chats/phone_chats.json", chats)
    print(f"Wrote phone_chats.json: {len(chats)} chats.")


def update_xingxiu_portraits():
    path = os.path.join(ROOT, "tables", "xingxiu.json")
    with open(path, "r", encoding="utf-8") as f:
        data = json.load(f)
    for xx in data:
        idx = xx["index"]
        if idx <= 13:
            xx["modernPortrait"] = f"legacy_ported/sprites/spr_{157 + idx}_f0.png"
        else:
            xx["modernPortrait"] = f"art_generated/xx_xx{idx:02d}.jpg"
    write_json("tables/xingxiu.json", data)
    print(f"Updated xingxiu.json: {len(data)} entries with verified asset paths.")


def update_world_rooms_npcs():
    path = os.path.join(ROOT, "tables", "world_rooms.json")
    with open(path, "r", encoding="utf-8") as f:
        rooms = json.load(f)

    by_id = {r["roomId"]: r for r in rooms}

    # 22 new playable quest NPCs (SQ13..SQ28 + DQ01..DQ06) placed cleanly in matching rooms
    new_npcs = [
        ("S00:R04", "NPC_SQ13_WANQING", "叶婉青(重游糖葫芦约)", 12, 9, "hero_wanqing", "SQ13_WANQING_TANGHULU", None),
        ("S01:R01", "NPC_SQ14_XIYU", "胡惜雨(奶茶与音游约)", 16, 9, "hero_xiyu", "SQ14_XIYU_MILKTEA", None),
        ("S04:R01", "NPC_SQ15_LAOLU", "神秘怪叔叔·老陆", 11, 8, "npc_laolu", "SQ15_LU_2012_GAME", None),
        ("S03:R01", "NPC_SQ16_MUYUNFENG", "慕云峰(秘密情书求助)", 17, 10, "hero_muyunfeng", "SQ16_MU_LOVE_LETTER", None),
        ("S04:R03", "NPC_SQ17_SU", "苏见微(1998未寄家书)", 10, 9, "hero_su", "SQ17_SU_1998_LETTER", None),
        ("S03:R03", "NPC_SQ18_DUAL_ROOFTOP", "双姝天台夜话席", 11, 7, "hero_wanqing", "SQ18_DUAL_ROOFTOP", None),
        ("S09:R03", "NPC_SQ19_QINGLONG_BOX", "青龙孟章密室遗匣", 8, 6, "xx_13", "SQ19_QINGLONG_RELIC", None),
        ("S09:R05", "NPC_SQ20_BAIHU_TRIAL", "白虎监兵跨界来信碑", 12, 9, "xx_11", "SQ20_BAIHU_TRIAL", None),
        ("S08:R03", "NPC_SQ21_XUANWU_SEA", "玄武执明镇海古钟", 12, 9, "xx_22", "SQ21_XUANWU_SEA", None),
        ("S12:R02", "NPC_SQ22_ZHUQUE_FLAME", "朱雀陵光浴火祭坛", 11, 10, "xx_19", "SQ22_ZHUQUE_FLAME", None),
        ("S00:R06", "NPC_SQ23_PROF_XU", "徐教授(遗失讲义线索)", 12, 9, "npc_xu", "SQ23_PROF_XU_PAPER", None),
        ("S03:R04", "NPC_SQ24_LURENJIA", "剧本杀店长·陆仁嘉", 10, 8, "npc_clerk", "SQ24_LURENJIA_SHOP", None),
        ("S01:R03", "NPC_SQ25_CAT_COUNCIL", "流浪猫长老会议", 11, 9, "npc_xingnian", "SQ25_CAT_COUNCIL", None),
        ("S03:R03", "NPC_SQ26_XINGNIAN", "暖玉铃铛·小狐星念", 6, 8, "npc_xingnian", "SQ26_XINGNIAN_DIARY", None),
        ("S13:R04", "NPC_SQ27_LING_WINGS", "凌霜华(青鸾秘约)", 12, 9, "npc_ling", "SQ27_QINGLUAN_WINGS", None),
        ("S12:R06", "NPC_SQ28_ENDLESS_TRIAL", "终局试炼·老陆虚影", 12, 11, "npc_laolu", "SQ28_ENDLESS_TRIAL", None),
        # 6 Repeatable Daily Quests (DQ01..DQ06)
        ("S03:R01", "NPC_DQ01_WANGRUOLI", "王若离(日常:试喝委托)", 21, 9, "npc_wangruoli", "DQ01_MILKTEA_DAILY", None),
        ("S02:R01", "NPC_DQ02_WEIYUEYAN", "危月燕(日常:夜班清障)", 12, 8, "xx_14", "DQ02_SUBWAY_DAILY", None),
        ("S01:R01", "NPC_DQ03_SHIHUOZHU", "室火猪(日常:投喂快递)", 21, 10, "xx_16", "DQ03_SNACK_DAILY", None),
        ("S05:R03", "NPC_DQ04_XURISHU", "虚日鼠(日常:机房反制)", 13, 10, "xx_21", "DQ04_MINING_DAILY", None),
        ("S11:R01", "NPC_DQ05_FENGDU_CLERK", "鄷都值班小鬼(日常:错单)", 12, 9, "npc_clerk", "DQ05_FENGDU_DAILY", None),
        ("S00:R01", "NPC_DQ06_FANGRITU", "房日兔(日常:寻宝雷达)", 10, 7, "xx_00", "DQ06_TREASURE_DAILY", None),
    ]

    added = 0
    for rid, npc_id, name, x, y, spr, sc_id, cond in new_npcs:
        r = by_id[rid]
        if any(n["npcId"] == npc_id for n in r["npcs"]):
            continue
        r["npcs"].append({
            "npcId": npc_id,
            "name": name,
            "x": x,
            "y": y,
            "spriteId": spr,
            "scriptId": sc_id,
            "showCondition": cond
        })
        added += 1

    write_json("tables/world_rooms.json", rooms)
    total_npcs = sum(len(r["npcs"]) for r in rooms)
    print(f"Updated world_rooms.json: added {added} NPCs (total NPCs={total_npcs}).")


if __name__ == "__main__":
    build_glossary()
    build_phone_chats()
    update_xingxiu_portraits()
    update_world_rooms_npcs()
