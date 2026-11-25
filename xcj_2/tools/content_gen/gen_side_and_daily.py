# -*- coding: utf-8 -*-
"""Generates 08_side_xingxiu_sq01_sq12.json, 09_side_bonds_sq13_sq28.json, and 10_daily_quests_dq01_dq06.json."""
from script_dsl import *


def build_side_xingxiu():
    scripts = []

    # SQ01: 箕水豹
    scripts.append(doc("SQ01_JISHUIBAO", "SQ01", {"type": "INTERACT_ACTOR", "actorId": "NPC_JISHUIBAO", "once": True}, [
        lock(), banner("支线 SQ01 · 暴雨涉水骑士", "电动车限速25？本座跑得比高铁还快"),
        *dlg([
            ("nar", "银杏路商业街暴雨倾盆，几名淋成落汤鸡的外卖骑手却在路边一脸懵逼地盯着手机订单：「刚刚一团蓝色水影嗖地接过我的保温箱，三分钟把全街十单全送完了还没扣超时费？！」"),
            ("fang", "happy", "这股熟悉的湿漉漉水灵气加上强迫症般的极速执念——绝对是<term id=\"GL_EAST_QINGLONG\">东方苍龙</term>·箕水豹！"),
            ("xx03", "smug", "哈哈哈被你认出来啦方天涯！现世这破电动自行车居然限速25公里每小时，滴滴滴叫得本座头疼，干脆自己踏水步替小哥们跑腿过过瘾！"),
            ("lu", "shock", "哥们你这速度直接能把江海市外卖平台算法干崩溃啊！顺便问下，你的「神速」真言这回生效吗？"),
            ("xx03", "angry", "闭嘴眼镜仔！！第一部神速真言写漏代码不生效那是前作程序员的锅，这回大地图移速+30%实打实生效！不信先跟本座过两招试速度！"),
            ("wanqing", "smug", "行呀，正好活动活动筋骨，输了乖乖跟我们回家！"),
        ]),
        battle("B21", allow_flee=False, can_lose=False),
        *dlg([
            ("xx03", "happy", "痛快！！速度跟上了，破盾也干脆！方天涯，本座箕水豹正式归队——记住，以后跑图记得把我神速真言装上，体验丝滑推图！"),
            ("fang", "happy", "成交！顺便给你带杯冰美式提提神！"),
        ]),
        grant_xx("XX03"),
        reward(gold=400, star_stone=5, item_id="ITEM_STAR_PILL_1", qty=1),
        set_flag("sq01_done", True),
        adv_quest("SQ01", 3),
        trigger_chat("CHAT_013_JISHUIBAO_DELIVERY"),
        unlock()
    ]))

    # SQ02: 尾火虎
    scripts.append(doc("SQ02_WEIHUOHU", "SQ02", {"type": "INTERACT_ACTOR", "actorId": "NPC_WEIHUOHU", "once": True}, [
        lock(), banner("支线 SQ02 · 夜市炭火之王", "高傲烈虎终究败给了孜然烤五花"),
        *dlg([
            ("nar", "老城夜市后院烧烤摊生意爆满，老板满脸玄学崇拜：「我家这口炭炉三天三夜不用加一块炭，烤出来的腰子和五花肉居然外焦里嫩自带金光！」"),
            ("fang", "deadpan", "不用掀炉盖我都猜得到里面趴着谁了……出来吧，<term id=\"GL_EAST_QINGLONG\">尾火虎</term>！"),
            ("xx04", "angry", "吼！！谁敢打扰本座修炼「精准控火三昧孜然大道」？！——咦，是方天涯？"),
            ("xx04", "smug", "哼！第一部里要不是老子高傲错过了，哪轮得到房日兔抢风头！不过现世这烤五花肉刷上蜂蜜辣椒面，确实比天庭干巴巴的仙果强多了！"),
            ("mu", "normal", "前辈既爱人间烟火，何不随我等同行，共护这片夜市不被归墟吞噬？"),
            ("xx04", "happy", "有理！但想请本座出山，先接住本座这炉「天火燎原」试试火候够不够旺！"),
        ]),
        battle("B22", allow_flee=False, can_lose=False),
        *dlg([
            ("xx04", "happy", "哈哈哈火候恰到好处，七分熟不焦边！行，从今往后本座尾火虎归你麾下——记得每天给本座投喂两串烤五花！"),
            ("wanqing", "happy", "好耶！咱们队里现在有吃播室火猪配炭火总监尾火虎，随时都能原地开烧烤摊了！"),
        ]),
        grant_xx("XX04"),
        reward(gold=500, star_stone=5, item_id="ITEM_ROAST_PORK", qty=3),
        set_flag("sq02_done", True),
        adv_quest("SQ02", 3),
        trigger_chat("CHAT_014_WEIHUOHU_BBQ"),
        unlock()
    ]))

    # SQ03: 毕月乌
    scripts.append(doc("SQ03_BIYUEWU", "SQ03", {"type": "INTERACT_ACTOR", "actorId": "NPC_BIYUEWU", "once": True}, [
        lock(), banner("支线 SQ03 · 校内外卖大盗", "加倍香菜烤冷面陷阱大获全胜"),
        *dlg([
            ("nar", "江海大学男寝楼下外卖架贴满了愤怒的告示：「连续三天偷吃烤冷面、却把香菜挑出来塞回塑料袋的怪盗，有种别跑！」"),
            ("lu", "angry", "连我那份加双蛋加烤肠的豪华烤冷面都惨遭毒手！！方天涯，这作案手法百分百是会「妙手空空」的星宿干的！"),
            ("wanqing", "smug", "别急，我刚才特意点了一份「十倍折耳根配三倍香菜烤冷面」当诱饵。嘘——黑影落下来了！"),
            ("xx02", "shock", "嘎！！呸呸呸！！这什么黑暗料理！！哪个缺德鬼在烤冷面里塞了半斤香菜和折耳根？！——糟糕，中计了！"),
            ("fang", "happy", "抓个现行！<term id=\"GL_WEST_BAIHU\">西方白虎</term>·毕月乌，还不乖乖束手就擒！"),
            ("xx02", "angry", "休想抓本乌鸦去蹲校园保安亭！先吃我一招「妙手空空·改」，这回不仅偷东西还能破盾！"),
        ]),
        battle("B23", allow_flee=False, can_lose=False),
        *dlg([
            ("xx02", "sad", "哎呦别拔我羽毛了！我赔钱还不行吗——这是我从校园抓娃娃机和归墟巡逻兵兜里顺出来的三千块零花钱，全归你们！"),
            ("lu", "happy", "哇塞，真金白银三千块！毕月乌大哥，原谅你了，以后打BOSS专偷稀有材料就靠你了！"),
        ]),
        grant_xx("XX02"),
        reward(gold=3000, star_stone=5, item_id="ITEM_GRILLED_NOODLE", qty=2),
        set_flag("sq03_done", True),
        adv_quest("SQ03", 3),
        trigger_chat("CHAT_011_BIYUEWU_TAKEOUT"),
        unlock()
    ]))

    # SQ04: 氐土貉
    scripts.append(doc("SQ04_DITUHE", "SQ04", {"type": "INTERACT_ACTOR", "actorId": "NPC_DITUHE", "once": True}, [
        lock(), banner("支线 SQ04 · V我50，东山再起", "这次休想再坑我一万三千两！"),
        *dlg([
            ("nar", "古玩巷转角支起了一块金光闪闪的折叠摊位，招牌上赫然写着：「上古星辰开光防挂科盲盒！今日疯狂星期四，V我50助我东山再起！」"),
            ("xx05", "smug", "这位玉树临风的小哥留步！看你印堂发亮，只要扫码转小神五十块钱，明天我让你成为江海首富——咦，这不是当年那个冤大头方天涯吗？！"),
            ("fang", "angry", "谁是冤大头！！第一部你在四方镇骗了我一万三千两银子买一堆破铜烂铁，这回落地现世不到三天你又开始割大学生韭菜了？！"),
            ("xx05", "blush", "咳咳！那叫天使轮风险投资，怎么能叫骗呢！再说了，这回只要你能识破本座三招商业套路并在切磋中胜过我，不仅分文不取，还倒贴你财运挂件！"),
        ]),
        choice("面对氐土貉推销的「999元开光防挂科星辰盲盒」，你决定：", [
            opt("sq04_expose", "当场揭穿：保底概率没公示，而且里面装的全是两块钱义乌玻璃珠！",
                effects=[add_stat("humanity_spark", 2)],
                steps=dlg([
                    ("xx05", "shock", "卧槽！！你怎么连我进货渠道都查得清清楚楚？！看来今天不亮出真本事是不行了！"),
                ])),
            opt("sq04_law", "掏出手机准备呼叫斗木獬发律师函并举报虚假宣传",
                effects=[add_bond("team", 2)],
                steps=dlg([
                    ("xx05", "shock", "别别别！千万别喊天庭法务部那个死板老头！我跟你正经打一场，输了立马收摊入伙！"),
                ])),
        ]),
        battle("B24", allow_flee=False, can_lose=False),
        *dlg([
            ("xx05", "happy", "佩服佩服！方老板这一部精明多了，再也坑不动啦！从今天起小神氐土貉帮你管账搞钱，保证财运滚滚来！"),
        ]),
        grant_xx("XX05"),
        reward(gold=1500, star_stone=6, item_id="ITEM_STAR_PILL_1", qty=1),
        set_flag("sq04_done", True),
        adv_quest("SQ04", 3),
        trigger_chat("CHAT_012_DITUHE_SCAM"),
        unlock()
    ]))

    # SQ05: 觜火猴
    scripts.append(doc("SQ05_ZUIHUOHOU", "SQ05", {"type": "INTERACT_ACTOR", "actorId": "NPC_ZUIHUOHOU", "once": True}, [
        lock(), banner("支线 SQ05 · 密室灵魂六问", "升级版吃瓜拷问，答错也不永久错过！"),
        *dlg([
            ("nar", "商业街旧街机厅地下室挂起了霓虹招牌：「星辰密室逃脱——答对灵魂拷问才能通关！」吧台后蹲着一只戴侦探帽、喝可乐的赤毛灵猴。"),
            ("xx09", "smug", "哟，方天涯！还记得第一部里被本座四道星宿题考得抓耳挠腮吗？放心，这一部废除了答错永久跑路的阴间设定，改成了「现世吃瓜灵魂拷问」！"),
            ("wanqing", "happy", "哦？吃瓜问题我最擅长了，放马过来吧！"),
            ("xx09", "happy", "第一问：二十八星宿总共分为东方青龙、西方白虎、南方朱雀、北方玄武四宫，每宫七宿——本作是不是全部28位都实装啦？"),
            ("lu", "smug", "送分题！28位全员实装，而且零永久错过！"),
            ("xx09", "smug", "不错不错！终极灵魂拷问来了：假如叶婉青和胡惜雨同时在奶茶店排队，你手里只剩最后一份限定款芋泥波波，你怎么办？"),
        ]),
        choice("面对觜火猴的终极修罗场灵魂拷问，你的答案是：", [
            opt("sq05_both", "插两根吸管让她们俩分着喝，我自己喝白开水——或者现场再去排一小时买第二杯！",
                effects=[add_bond("wanqing", 8), add_bond("xiyu", 8), add_stat("dual_harmony", 6)],
                steps=dlg([
                    ("wanqing", "happy", "哼，这求生欲我给满分！"),
                    ("xx09", "happy", "哈哈哈哈端水宗师！！比上一部那根木头脑袋开窍一百倍！"),
                ])),
            opt("sq05_wq", "先递给青儿，再哄着惜雨一起去买热可可！",
                effects=[add_bond("wanqing", 10)],
                steps=dlg([
                    ("wanqing", "blush", "算你有良心！"),
                    ("xx09", "smug", "偏心眼也要哄全套，机灵！"),
                ])),
            opt("sq05_xy", "先给刚下凡没喝过现世奶茶的惜雨尝第一口，青儿那边加倍补偿十串糖葫芦！",
                effects=[add_bond("xiyu", 10)],
                steps=dlg([
                    ("xx09", "smug", "有理有据，糖葫芦永远能精准收买青儿！"),
                ])),
        ]),
        *dlg([
            ("xx09", "happy", "问答满分！不过想拿走本座的「炼丹+1」和「暴击3」真言，还得跟本座在密室机关里痛快切磋一局！"),
        ]),
        battle("B25", allow_flee=False, can_lose=False),
        *dlg([
            ("xx09", "happy", "打得过瘾！密室先挂牌歇业，本座觜火猴随你去掀翻西王母的蟠桃宴！"),
        ]),
        grant_xx("XX09"),
        reward(gold=800, star_stone=6, item_id="ITEM_COLA", qty=2),
        set_flag("sq05_done", True),
        adv_quest("SQ05", 3),
        trigger_chat("CHAT_015_ZUIHUOHOU_MBTI"),
        unlock()
    ]))

    # SQ06: 奎木狼
    scripts.append(doc("SQ06_KUIMULANG", "SQ06", {"type": "INTERACT_ACTOR", "actorId": "NPC_KUIMULANG", "once": True}, [
        lock(), banner("支线 SQ06 · 铁血深蹲教练", "练出八块腹肌雪耻归来的白虎硬汉"),
        *dlg([
            ("nar", "商业街24小时健身房里传来震耳欲聋的口号声：「核心收紧！！深蹲再加三组！！连一百个深蹲都做不完还想考过体测？！」"),
            ("fang", "shock", "那位披着健身毛巾、肌肉块块如花岗岩的银狼教练……是<term id=\"GL_WEST_BAIHU\">奎木狼</term>？！"),
            ("xx11", "smug", "哼！方天涯！当年在星辰界四方镇和绝情谷连输给你两次，本座痛定思痛——来到现世后天天举铁加蛋白粉，终于练成了无懈可击的八块腹肌！"),
            ("lu", "sad", "狼哥您体脂率都降到5%了，咱能不能别逼我跟着做一千个深蹲……"),
            ("xx11", "angry", "废话少说！想请本座出山助战，先接下本座的铁血体能实战课！"),
        ]),
        battle("B26", allow_flee=False, can_lose=False),
        *dlg([
            ("xx11", "happy", "哈哈哈好身手！你们这帮现世大学生看着瘦弱，爆发力和默契却强得离谱！本座奎木狼愿随你们出战，顺便每天督促你们拉伸放松！"),
            ("mu", "happy", "奎前辈筋骨强健，改日必与前辈同练晨功！"),
        ]),
        grant_xx("XX11"),
        reward(gold=900, star_stone=6, item_id="ITEM_STAR_PILL_2", qty=1),
        set_flag("sq06_done", True),
        adv_quest("SQ06", 3),
        trigger_chat("CHAT_016_KUIMULANG_GYM"),
        unlock()
    ]))

    # SQ07: 胃土雉
    scripts.append(doc("SQ07_WEITUZHI", "SQ07", {"type": "INTERACT_ACTOR", "actorId": "NPC_WEITUZHI", "once": True}, [
        lock(), banner("支线 SQ07 · 华强北炼器宗师", "从打沧水剑进化到手搓液冷显卡"),
        *dlg([
            ("nar", "废弃网吧角落居然闪烁着炫酷的RGB水冷管灯效！一位头戴护目镜、左手电烙铁右手打铁锤的羽冠工匠正全神贯注焊接一块发光芯片。"),
            ("xx12", "happy", "哎呀方小子来得正好！我刚帮老朋友吴前贵在现世盘了个二手装机铺——你说现世的3D打印加分体式水冷散热，拿来改造成现代炼器炉是不是天才创意？！"),
            ("fang", "happy", "不愧是当年在星辰界痴迷锻剑的<term id=\"GL_WEST_BAIHU\">胃土雉</term>前辈！您连沧水剑都加上液冷散热管了？！"),
            ("lu", "shock", "前辈！您这台星力水冷机箱居然把「凝炼」真言的耗蓝压到硬上限80%还不死机？！求收我当徒弟！"),
            ("xx12", "smug", "哈哈哈哈好说好说！先把我新造的「磐石护心」防御测试机打爆做完压力测试，本座立刻打包工具箱跟你回天机工坊！"),
        ]),
        battle("B27", allow_flee=False, can_lose=False),
        *dlg([
            ("xx12", "happy", "完美！散热曲线稳得一批！这把现世改装法器材料和本座的「凝炼」真言全归你们啦！"),
        ]),
        grant_xx("XX12"),
        reward(gold=1000, star_stone=7, item_id="MAT_CHIP_QUARTZ", qty=3),
        set_flag("sq07_done", True),
        adv_quest("SQ07", 3),
        trigger_chat("CHAT_017_WEITUZHI_PC"),
        unlock()
    ]))

    # SQ08: 心月狐
    scripts.append(doc("SQ08_XINYUEHU", "SQ08", {"type": "INTERACT_ACTOR", "actorId": "NPC_XINYUEHU", "once": True}, [
        lock(), banner("支线 SQ08 · 旧衫映狐影", "月华流照，故人旧梦犹温"),
        *dlg([
            ("nar", "玄阴雪峰红衣旧亭中，月色如银。一位身着典雅暗红汉服的神秘女店主正轻轻抚平袖口上的月牙刺绣。"),
            ("xx08", "sad", "方公子，惜雨小姐……想不到我们还能在玄阴雪峰再会。这些年我在现世开了家国风汉服馆，总爱做些像极了当年清凝夫人初见苏星君时的衣裳。"),
            ("xiyu", "happy", "心月狐姐姐，娘亲方才还提起你呢。她说谢谢你这些年一直替狐族记着那段温柔往事。"),
            ("xx08", "normal", "这旧亭里尚余几缕被西王母留下的暗月残魇。请与我并肩净化这三道残影，我便重回索星石，以「暗月噬灵」伴诸位踏平瑶池！"),
        ]),
        battle("B28", allow_flee=False, can_lose=False),
        *dlg([
            ("xx08", "happy", "月色清澈如初了。方公子，惜雨，青儿——愿此去前程似锦，再无分离之苦。"),
        ]),
        grant_xx("XX08"),
        reward(gold=1200, star_stone=8, item_id="ITEM_STAR_PILL_2", qty=1),
        set_flag("sq08_done", True),
        adv_quest("SQ08", 3),
        unlock()
    ]))

    # SQ09: 角木蛟
    scripts.append(doc("SQ09_JIAOMUJIAO", "SQ09", {"type": "INTERACT_ACTOR", "actorId": "NPC_JIAOMUJIAO", "once": True}, [
        lock(), banner("支线 SQ09 · 枯木逢春之约", "太素剑意重逢旧搭档"),
        *dlg([
            ("nar", "道德宗残墟演武场古树参天，狂暴的青色荆棘在石台间疯狂抽打。一头苍青鳞甲的木龙正因残余戾气焦躁咆哮。"),
            ("mu", "sad", "是<term id=\"GL_EAST_QINGLONG\">角木蛟</term>……当年我被心魔所惑时，曾以戾气强行驱使它，以至于它落入星隙后仍被旧怨缠身。"),
            ("xx13", "angry", "慕云峰！！昔日你我皆困于执念深渊，今日你既提剑归来，便让我瞧瞧你的剑心究竟有没有真正清澄！"),
            ("mu", "normal", "好！昔日之过，今日慕云峰以彻底洗净戾气的太素剑意，堂堂正正安抚你的怒火！方兄，助我一臂之力！"),
        ]),
        battle("B29", allow_flee=False, can_lose=False),
        *dlg([
            ("xx13", "happy", "……好一股光明磊落的剑气！云峰，你真的走出来了。哈哈，顺便一提，我在江海植物园刷园艺修剪短视频可解压了——走吧，随你再战一场！"),
            ("fang", "happy", "拿到角木蛟的「定力真言」啦！而且这一部定力绝不会再误拦截友方加血加攻Buff，爽爆！"),
        ]),
        grant_xx("XX13"),
        reward(gold=1400, star_stone=8, item_id="ITEM_STAR_PILL_2", qty=1),
        set_flag("sq09_done", True),
        adv_quest("SQ09", 3),
        unlock()
    ]))

    # SQ10: 柳土獐
    scripts.append(doc("SQ10_LIUTUZHANG", "SQ10", {"type": "INTERACT_ACTOR", "actorId": "NPC_LIUTUZHANG", "once": True}, [
        lock(), banner("支线 SQ10 · 反内卷植树节", "拯救被007催花榨干的秃头园丁"),
        *dlg([
            ("nar", "归墟大厦66层生态花园中庭，一只头顶只剩三根呆毛、黑眼圈快掉到下巴的温顺神兽正哭丧着脸对着一排会议室绿萝疯狂输灵气。"),
            ("xx23", "sad", "呜呜呜……别再发周报催我催花了……归墟行政部说要「打造四季如春的高效办公氧吧」，把我关在这儿007连轴转了三个月，我的灵毛都快掉光了……"),
            ("su", "angry", "归墟连南方朱雀星宿都能当成免费盆栽加湿器压榨？！方天涯，砸烂这台007催生矩阵，咱们带柳土獐去江海大学植物园晒太阳！"),
            ("xx23", "shock", "小心！行政部的安保傀儡冲过来了——打赢它们我就立刻提交离职申请跟你们跑路！"),
        ]),
        battle("B30", allow_flee=False, can_lose=False),
        *dlg([
            ("xx23", "happy", "自由的空气！！太感动了！！以后谁敢提无偿加班，本座用「垂柳缚龙」把他的日程表全推迟40%！"),
        ]),
        grant_xx("XX23"),
        reward(gold=1600, star_stone=8, item_id="ITEM_STAR_PILL_3", qty=1),
        set_flag("sq10_done", True),
        adv_quest("SQ10", 3),
        unlock()
    ]))

    # SQ11: 牛金牛
    scripts.append(doc("SQ11_NIUJINNIU", "SQ11", {"type": "INTERACT_ACTOR", "actorId": "NPC_NIUJINNIU", "once": True}, [
        lock(), banner("支线 SQ11 · 粉碎打卡机！", "牛马觉醒之日，一斧劈开996"),
        *dlg([
            ("nar", "归墟大厦42层「KPI渡劫室」烟尘滚滚！一尊披着鎏金重甲、手持巨斧的魁梧神牛正双目赤红，一斧子把墙上的人脸识别打卡机劈成了两半！"),
            ("xx24", "angry", "哞——！！把本座<term id=\"GL_NORTH_XUANWU\">北方玄武</term>·牛金牛骗来当永动灵能电池就算了，迟到一分钟居然还扣本座三百功德绩效？！今天老牛宣布彻底觉醒，粉碎所有996打卡机！！"),
            ("lu", "happy", "牛哥太燃了！！简直是全体打工人与早八大学生的精神图腾！"),
            ("xx24", "angry", "归墟人事督察傀儡又围上来了！各位英雄，随老牛一起把这帮黑心监工砸个稀巴烂！"),
        ]),
        battle("B31", allow_flee=False, can_lose=False),
        *dlg([
            ("xx24", "happy", "痛快！！老牛发表正式《牛马觉醒宣言》：绝不内卷，绝不白干，只为值得守护的伙伴挥斧破岳！归队！"),
        ]),
        grant_xx("XX24"),
        reward(gold=1800, star_stone=9, item_id="MAT_STARFIRE_SHARD", qty=2),
        set_flag("sq11_done", True),
        adv_quest("SQ11", 3),
        unlock()
    ]))

    # SQ12: 轸水蚓
    scripts.append(doc("SQ12_ZHENSHUIYIN", "SQ12", {"type": "INTERACT_ACTOR", "actorId": "NPC_ZHENSHUIYIN", "once": True}, [
        lock(), banner("支线 SQ12 · 生死簿SQL优化", "最后一位朱雀宿：数据库强迫症书虫"),
        *dlg([
            ("nar", "鄷都轮回SQL档案库里，成千上万块发光玉简漂浮在机架之间。一条戴着厚底眼镜、尾巴疯狂敲击键盘的清蓝水蛇星宿正急得团团转。"),
            ("xx27", "angry", "天杀的太白稽核官！！他临走前把生死簿主表全表锁死了，还把五条轮回索引全改成了笛卡尔积慢查询！我堂堂最后一位<term id=\"GL_SOUTH_ZHUQUE\">南方朱雀宿</term>·轸水蚓强迫症都要犯了！！"),
            ("lu", "happy", "交给我！！加联合复合索引、清掉幽灵死锁事务——不过外面的乱流数据怪正往服务器扑过来，天涯你们替我争取三十秒！"),
            ("xx27", "happy", "太棒了眼镜小哥！只要你们帮我护住主库完成优化，我就把破除仙帝绝对双防减伤的终极奥义「水载万川」全盘托付给你们！"),
        ]),
        battle("B32", allow_flee=False, can_lose=False),
        *dlg([
            ("lu", "happy", "Query OK, 0.002 sec！全部索引修复完毕，轩明子和仇谷主的来生桃花记录已经加上三副本强一致保护！"),
            ("xx27", "happy", "舒坦！！强迫症彻底被治愈了！方少侠，轸水蚓正式归位——若是二十八宿全部集齐，天星岩一战必将惊天动地！"),
        ]),
        grant_xx("XX27"),
        reward(gold=2200, star_stone=10, item_id="ITEM_STAR_PILL_3", qty=2),
        set_flag("sq12_done", True),
        adv_quest("SQ12", 3),
        unlock()
    ]))

    return write_script_file("08_side_xingxiu_sq01_sq12.json", scripts)


def build_side_bonds_and_lore():
    scripts = []

    # SQ13: 一串迟来的糖葫芦 (Wanqing personal)
    scripts.append(doc("SQ13_WANQING_TANGHULU", "SQ13", {"type": "INTERACT_ACTOR", "actorId": "NPC_SQ13_WANQING", "once": True}, [
        lock(), bgm("bgm_legacy_02_warm"),
        banner("羁绊支线 SQ13 · 一串迟来的糖葫芦", "把无崖山的老味道，复刻在江海的夕阳下"),
        *dlg([
            ("nar", "黄昏时分，江海大学人文学院花园镀上一层温柔暖金。叶婉青正站在长椅旁，盯着手里一小袋新鲜山楂微微出神。"),
            ("wanqing", "normal", "天涯，你来了。彻底觉醒前世记忆之后，我老是想起无崖观门口那位卖糖葫芦的老爷爷——可惜现世街边的糖衣总觉得太甜腻，少了一点山风的味道。"),
            ("fang", "happy", "包在我身上！我早就向王师姐借了铜锅和现世冰糖、外加一点点桂花干，今天咱们就在花园凉亭亲手熬一锅「无崖山限定复刻版」！"),
            ("wanqing", "smug", "哦？堂堂早八剑仙还会熬糖浆？别一会儿把锅烧穿了触发消防喷淋啊！"),
            ("nar", "二十分钟后，两人手忙脚乱地串好山楂、蘸满琥珀色脆糖浆。虽然有两颗糖壳挂歪得像抽象雕塑，但山楂酸甜混着桂花香弥漫开来。"),
            ("wanqing", "happy", "咔嚓——唔！就是这个脆度！！酸酸甜甜的，一点都不腻……"),
            ("wanqing", "sad", "方天涯，其实前阵子刚想起灭门那段记忆时，我夜里偷偷难过过很久。可咬下这口糖葫芦突然觉得——师父和师兄一定不想看我困在过去里哭。"),
            ("fang", "normal", "青儿，过去的痛咱们记在心里，未来的甜咱们一串一串补回来。你不是任何人的影子，你是执扇破局的叶婉青。"),
            ("wanqing", "blush", "……讨厌，突然讲这么肉麻的话。诺，这把结合了无崖青鸾灵纹与现世工艺的新扇「青鸾落霞扇」图纸我画好了，以后并肩作战，我可不会再输给任何人！"),
            ("nar", "夕阳把两人的影子拉得很长。叶婉青将最好看的那串糖葫芦塞进方天涯手里，笑得比晚霞更明媚。"),
        ]),
        add_bond("wanqing", 15),
        add_stat("dual_harmony", 5),
        reward(gold=1500, star_stone=8, item_id="ITEM_TANGHULU_BOX", qty=3),
        set_flag("sq13_done", True),
        adv_quest("SQ13", 3),
        unlock()
    ]))

    # SQ14: 星君的奶茶初体验 (Xiyu personal)
    scripts.append(doc("SQ14_XIYU_MILKTEA", "SQ14", {"type": "INTERACT_ACTOR", "actorId": "NPC_SQ14_XIYU", "once": True}, [
        lock(), bgm("bgm_night_market"),
        banner("羁绊支线 SQ14 · 星君的奶茶初体验", "九霄凤鸣琴手速，血洗街机厅音游榜"),
        *dlg([
            ("nar", "银杏路商业街灯火璀璨。换上一身素雅连衣裙的胡惜雨正好奇地端详着手里那杯插着粗吸管的芋泥波波奶茶。"),
            ("xiyu", "shock", "天哥，这杯「三分糖少冰」之中圆润软糯的黑珠究竟是何种灵丹？入口竟如此甘甜爽滑！"),
            ("fang", "happy", "哈哈哈哈那叫黑糖珍珠，不是灵丹！走，既然都逛商业街了，带你去体验现世两大终极秘境——抓娃娃机和街机厅音游！"),
            ("nar", "十分钟后，抓娃娃机前围满了目瞪口呆的路人——胡惜雨凭借精准的星轨弹道计算，连续投币五次夹出五只毛茸茸的小狐狸玩偶。"),
            ("xiyu", "happy", "这铁爪的摆动轨迹颇有几分星象规律，倒也不难。这只最胖的送给青儿，这只银白的留给小星念。"),
            ("nar", "随后两人步入音游区。看着屏幕上密密麻麻倾泻而下的最高难度音符瀑布，胡惜雨轻挽衣袖，十指如弹凤鸣古琴般化出残影！"),
            ("nar", "三分钟后，全店屏幕爆出金色特效：【ALL PERFECT · 新纪录 1,000,000 分！】周围高中生集体下巴掉地：「姐姐您是国家队隐藏职业选手吗？！」"),
            ("xiyu", "blush", "呵呵……比在星宿宫独自抚琴三千年热闹多了。天哥，谢谢你带我真正看一眼这方充满烟火气的人间。"),
            ("fang", "happy", "这还只是第一站呢！以后海边烟花、跨年夜市、大学校园，我一点点全都带你逛遍！"),
            ("xiyu", "happy", "嗯。这份「凤鸣九霄·改」的琴弦共鸣已彻底圆融——无论星海多辽阔，惜雨的琴音永远为你而鸣。"),
        ]),
        add_bond("xiyu", 15),
        add_stat("dual_harmony", 5),
        reward(gold=1500, star_stone=8, item_id="ITEM_TARO_MILKTEA", qty=3),
        set_flag("sq14_done", True),
        adv_quest("SQ14", 3),
        unlock()
    ]))

    # SQ15: 那款2012年的老游戏 (Lu Zhiyuan personal)
    scripts.append(doc("SQ15_LU_2012_GAME", "SQ15", {"type": "INTERACT_ACTOR", "actorId": "NPC_SQ15_LAOLU", "once": True}, [
        lock(), bgm("bgm_legacy_02_warm"),
        banner("羁绊支线 SQ15 · 那款2012年的老游戏", "跨越十余年的两界共振代码"),
        *dlg([
            ("nar", "灵动软件园旧大门旁的二手装机铺里，一位留着山羊胡、穿着发黄文化衫的大叔正拿着放大镜焊一块2012年的手机测试主板。"),
            ("lu", "happy", "二叔！！不对，老陆叔！我把天涯从二手市场淘来的初代《星辰劫》测试卡带带来啦！"),
            ("laolu", "smug", "哟，阿远！还有这位就是天天在梦里把《星辰劫》当纪录片演的方同学吧？来，喝口枸杞茶。"),
            ("fang", "shock", "老陆前辈，您当年真是苏星澜前辈的大学死党？那款老游戏真是靠梦境信号写出来的？！"),
            ("laolu", "sad", "哈哈，1998年星澜失踪后，我夜夜梦到漫天星辰和二十八道篆文算法。我一介码农不懂修仙，只好一边掉头发一边用J2ME把它写成单机RPG，想着万一哪天有人通关了，就能替我给星澜递个信。"),
            ("lu", "sad", "二叔……您当年写的那些防除零补丁和星宿数据结构，虽然藏着好几个让人笑死的小Bug，却阴差阳错成了连通两界的共振天线！"),
            ("laolu", "happy", "臭小子还敢吐槽你叔的代码有Bug！来来来，卡带里的隐藏彩蛋扇区我修好了——里面封存着星澜留下的「零号天机盘」硬件架构图，顺便还附赠一张通天阁顶层彩蛋试炼门票！"),
            ("lu", "happy", "谢啦二叔！！天涯，等这场仗打完，咱们也把这段经历写成一部零Bug、28宿全齐、还不用花钱等锻造倒计时的新《星辰劫Ⅱ》！"),
            ("fang", "happy", "一言为定！顺便把你画得帅一点，免得你天天吐槽自己像工具人！"),
        ]),
        add_bond("lu", 20),
        add_bond("team", 10),
        reward(gold=1800, star_stone=8, item_id="ITEM_ICED_AMERICANO", qty=3),
        set_flag("sq15_done", True),
        adv_quest("SQ15", 3),
        unlock()
    ]))

    # SQ16: 绝情奶茶的红线 (Muyunfeng personal)
    scripts.append(doc("SQ16_MU_LOVE_LETTER", "SQ16", {"type": "INTERACT_ACTOR", "actorId": "NPC_SQ16_MUYUNFENG", "once": True}, [
        lock(), bgm("bgm_night_market"),
        banner("羁绊支线 SQ16 · 绝情奶茶的红线", "古风钢铁直男的现代情书大作战"),
        *dlg([
            ("nar", "老城夜市拐角阴影里，向来泰山崩于前而色不变的道德宗前首徒慕云峰正紧皱眉头，两根手指战战兢兢戳着智能手机屏幕。"),
            ("fang", "happy", "慕兄？你躲在电线杆后面干嘛呢，手里还捧着一束桂花？"),
            ("mu", "blush", "咳！方兄小声些！切莫让若离听见……下月初七乃若离生辰，慕某想学现世礼节，亲手在手机上订一枚蛋糕并写一封书信赠予她。"),
            ("mu", "sad", "奈何这语音输入总将「此生不负卿」错识为「吃生不付钱」，若离见了怕是要拿奶茶摇雪克杯砸我……"),
            ("fang", "happy", "哈哈哈哈「吃生不付钱」笑死我了！！别慌慕兄，今天兄弟手把手教你现代浪漫三件套：九宫格手写情书、外卖定时备注、加夜市天台看烟花！"),
            ("nar", "半小时后，在方天涯与叶婉青的远程军师指导下，慕云峰终于工工整整写下一段真挚滚烫的话，并成功完成了人生第一笔零错字手机下单。"),
            ("nar", "傍晚，绝情奶茶铺打烊时，王若离打开蛋糕盒，看着那张歪歪扭扭却字字赤诚的卡片，眼角微微泛红，嘴上却依旧飒爽嘴硬。"),
            ("ruoli", "blush", "……「昔年绝情谷外风雪重，今朝夜市灯火暖，愿与若离共煮一世茶」。哼，算你这根木头剑修开窍了。蛋糕不错，回头方天涯他们来喝奶茶一律免单！"),
            ("mu", "happy", "多谢方兄相助！心结既开，吾之太素剑意已达「太素无双」之境！此后无论面对何等强敌，慕某定为诸位挡下万钧雷霆！"),
        ]),
        add_bond("muyunfeng", 20),
        add_bond("team", 10),
        reward(gold=1800, star_stone=8, item_id="ITEM_HERB_TEA", qty=3),
        set_flag("sq16_done", True),
        adv_quest("SQ16", 3),
        unlock()
    ]))

    # SQ17: 1998的未寄家书 (Su Jianwei personal)
    scripts.append(doc("SQ17_SU_1998_LETTER", "SQ17", {"type": "INTERACT_ACTOR", "actorId": "NPC_SQ17_SU", "once": True}, [
        lock(), bgm("bgm_legacy_03_remembrance"),
        banner("羁绊支线 SQ17 · 1998的未寄家书", "跨越二十余载的迟到回音"),
        *dlg([
            ("nar", "1998纸质档案室的木桌前，苏见微小心翼翼拂去一个泛黄牛皮纸信封上的尘埃。里面夹着一张老式大学照片和一封字迹温润的钢笔信。"),
            ("su", "sad", "天涯，陪我坐一会儿吧。从鄷都回来后，我在大伯旧档案夹层里找到了这封1998年他失踪前夜写给我爸的信，当时还没来得及贴邮票。"),
            ("fang", "normal", "上面写了什么？"),
            ("su", "sad", "他说他发现了一道能通往星海的异常坐标，担心一去难返，特意叮嘱我爸照顾好家里，还夸刚满三岁的我「小微这丫头眼神机灵，将来一定是个不怕权贵的好姑娘」。"),
            ("su", "normal", "以前我一直以为大伯是不负责任地抛下家人消失了，所以我拼命读审计、拼命查归墟，连休假都不敢，好像慢一步就会辜负他。"),
            ("fang", "happy", "现在终于知道啦——他一直在另一个世界当大英雄，还给你留了一位超厉害的堂妹胡惜雨！"),
            ("su", "happy", "是啊……昨晚我把这封信扫描打印出来，连同惜雨写给二叔的问候信一起寄回老宅了。我爸给我打了两个小时电话，哭得像个小孩，说二十多年心里那块石头终于落了地。"),
            ("su", "smug", "谢谢你一直陪在我身边，方天涯。现在我不再是为了查案而挥刃——我是为了守护我们这群不肯向996和天道低头的新家人。双刃「星澜司南」，彻底解封！"),
        ]),
        add_bond("su", 20),
        add_bond("team", 10),
        reward(gold=2000, star_stone=8, item_id="ITEM_STAR_PILL_2", qty=1),
        set_flag("sq17_done", True),
        adv_quest("SQ17", 3),
        unlock()
    ]))

    # SQ18: 双姝夜话·不醉不归 (Wanqing & Xiyu Dual Harmony CORE!)
    scripts.append(doc("SQ18_DUAL_ROOFTOP", "SQ18", {"type": "INTERACT_ACTOR", "actorId": "NPC_SQ18_DUAL_ROOFTOP", "once": True}, [
        lock(), bgm("bgm_ending_peachblossom"),
        banner("双姝核心支线 SQ18 · 双姝夜话·不醉不归", "撇开方天涯的天台果酒密谈"),
        *dlg([
            ("nar", "星夜微风拂过老城编辑部天台。叶婉青与胡惜雨难得把方天涯支去楼下排长队买烤冷面，两人在小圆桌旁摆上了王若离酿的低度青梅果酒。"),
            ("wanqing", "happy", "来，星君大人，现世特供青梅酒——敬你辞职下凡成功，顺便敬我撕碎了那个狗屁二选一剧本！"),
            ("xiyu", "happy", "干杯，青儿。说来惭愧，在星宿宫那段日子，我最怕的就是回到现世后，你会怪我当年未能拦住天庭诏书、害我们天各一方。"),
            ("wanqing", "normal", "傻话。我在无崖残影里早就看明白了——真正逼我们互相消耗、非要留下遗憾的，从来不是你，也不是我，是那群高高在上把感情当筹码的老神仙！"),
            ("wanqing", "smug", "再说了，咱俩联手合击的《双姝同心·逆星斩》伤害那么高，把方天涯那根榆木脑袋管得服服帖帖的，哪轮得到天道挑拨离间？"),
            ("xiyu", "blush", "呵呵……青儿还是这般直率耀眼。对了，小星念在铃铛里听说青姨要做现世糖葫芦给她吃，方才高兴得在里面转了三个圈呢。"),
            ("wanqing", "happy", "真的吗？！那我明天再去买十斤最好的大红山楂！来，惜雨，咱们先在天台草拟一份《战后方天涯家务与奶茶跑腿公约》——"),
            ("nar", "楼下提着四大袋夜宵气喘吁吁爬上楼梯的方天涯，突然莫名其妙打了个喷嚏。"),
            ("fang", "shock", "阿嚏！怎么感觉天台上传来一股极其温馨又极其危险的合谋气息……"),
            ("wanqing", "happy", "来得正好方大侠！快把烤冷面放下，过来签字按手印！"),
            ("xiyu", "happy", "放心天哥，条款很公道——余生漫长，我们三人同心同行，绝不再分离。"),
        ]),
        add_stat("dual_harmony", 25),
        add_bond("wanqing", 10),
        add_bond("xiyu", 10),
        reward(gold=2000, star_stone=10, item_id="ITEM_FULL_HP_PILL", qty=2),
        set_flag("sq18_done", True),
        adv_quest("SQ18", 3),
        trigger_chat("CHAT_029_DUAL_ROOFTOP_AFTER"),
        unlock()
    ]))

    # SQ19..SQ22: Four Divine Guardian Armor Trials
    scripts.append(doc("SQ19_QINGLONG_RELIC", "SQ19", {"type": "INTERACT_ACTOR", "actorId": "NPC_SQ19_QINGLONG_BOX", "once": True}, [
        lock(), bgm("bgm_legacy_04_mystery"),
        banner("神装支线 SQ19 · 青龙孟章遗匣", "致敬第一部道德宗密室的东方苍龙传承"),
        *dlg([
            ("nar", "道德宗密室遗迹深处，一座刻满东方苍龙七宿星纹的青铜遗匣缓缓浮现。"),
            ("mu", "normal", "此地正是昔年道德宗珍藏青龙神君残甲的密室！只是当年密室机关凶险，如今已被星隙守卫占据。"),
            ("xx00", "smug", "小意思！有本兔大姐和东方苍龙气息共鸣，击败这尊青龙守卫机关，就能把改良版「青龙神君·改」套装收入囊中！"),
            ("fang", "smug", "开匣试炼，开始！"),
        ]),
        battle("B33", allow_flee=False, can_lose=False),
        *dlg([
            ("nar", "青铜遗匣轰然开启，湛青流光化作神君战甲落入背包！"),
            ("wanqing", "happy", "速度与木雷增伤拉满！这下咱们的先手爆发更上一层楼了！"),
        ]),
        reward(gold=2500, star_stone=10, item_id="ARM_SET11_ARMOR", qty=1),
        set_flag("sq19_done", True),
        adv_quest("SQ19", 3),
        unlock()
    ]))

    scripts.append(doc("SQ20_BAIHU_TRIAL", "SQ20", {"type": "INTERACT_ACTOR", "actorId": "NPC_SQ20_BAIHU_TRIAL", "once": True}, [
        lock(), bgm("bgm_legacy_01_battle"),
        banner("神装支线 SQ20 · 白虎监兵之试", "吕林与陆小凤后人的跨界来信"),
        *dlg([
            ("nar", "绝情谷旧庭石碑上夹着一封盖有火漆印的豪迈书信——署名为昔日星辰界豪侠吕林与陆小凤留下的跨界秘藏线索！"),
            ("fang", "happy", "哈哈哈哈吕林大哥和陆小凤！第一部里最讲义气的一对搭档，他们把西方白虎监兵圣物藏在了这处试炼阵里！"),
            ("xx01", "smug", "汪！西方白虎的传承就该由最能打的战士继承！击碎试炼石灵，拿走白虎神君战甲！"),
        ]),
        battle("B34", allow_flee=False, can_lose=False),
        *dlg([
            ("nar", "金白剑鸣震动山谷，白虎监兵神甲凝成实形！"),
            ("mu", "happy", "攻防兼备，锋芒毕露！多谢吕兄与陆兄跨界相赠！"),
        ]),
        reward(gold=2600, star_stone=10, item_id="ARM_SET12_ARMOR", qty=1),
        set_flag("sq20_done", True),
        adv_quest("SQ20", 3),
        unlock()
    ]))

    scripts.append(doc("SQ21_XUANWU_SEA", "SQ21", {"type": "INTERACT_ACTOR", "actorId": "NPC_SQ21_XUANWU_SEA", "once": True}, [
        lock(), bgm("bgm_boss_xingxiu"),
        banner("神装支线 SQ21 · 玄武执明镇海", "镇压东海灯塔下的玄冥海妖"),
        *dlg([
            ("nar", "东海灯塔礁洞深处寒浪拍岸，一口刻有北方玄武龟蛇纹的古老镇海钟剧烈嗡鸣。"),
            ("xx22", "normal", "海沟里的上古玄冥海妖被归墟星隙吵醒了……如果放任不管，今晚涨潮会淹掉滨海渔村的……我来开盾，大家一起镇压它！"),
            ("su", "smug", "没问题，顺便继承执明神君的玄武御水战甲！"),
        ]),
        battle("B35", allow_flee=False, can_lose=False),
        *dlg([
            ("nar", "海啸平息，蔚蓝月光映照灯塔，玄武执明神甲自古钟内腾空而起！"),
            ("xx22", "happy", "太好了……渔村平安无事，我又能安心回水塔听歌啦。"),
        ]),
        reward(gold=2800, star_stone=12, item_id="ARM_SET13_ARMOR", qty=1),
        set_flag("sq21_done", True),
        adv_quest("SQ21", 3),
        unlock()
    ]))

    scripts.append(doc("SQ22_ZHUQUE_FLAME", "SQ22", {"type": "INTERACT_ACTOR", "actorId": "NPC_SQ22_ZHUQUE_FLAME", "once": True}, [
        lock(), bgm("bgm_boss_xingxiu"),
        banner("神装支线 SQ22 · 朱雀陵光浴火", "通天阁二层隐秘火殿终极锻甲"),
        *dlg([
            ("nar", "逆行通天阁二层朱雀炎廊暗门之后，赤金圣火熊熊燃烧，陵光神君的浴火试炼祭坛正等待真正能承载炎威的勇者。"),
            ("xiyu", "normal", "南方朱雀之火焚尽虚妄，亦能重塑新生。天哥、青儿，让我们一同通过陵光试炼！"),
            ("xx19", "happy", "朱雀七宿在此为星君助威！！燃起来吧！"),
        ]),
        battle("B36", allow_flee=False, can_lose=False),
        *dlg([
            ("nar", "赤羽清啼响彻塔层，浴火重生的朱雀神君神甲光芒万丈！"),
            ("fang", "happy", "四大神君神装全部齐活！这下仙帝和西王母真得掂量掂量了！"),
        ]),
        reward(gold=3000, star_stone=12, item_id="ARM_SET14_ARMOR", qty=1),
        set_flag("sq22_done", True),
        adv_quest("SQ22", 3),
        unlock()
    ]))

    # SQ23: 徐教授的神秘算法
    scripts.append(doc("SQ23_PROF_XU_PAPER", "SQ23", {"type": "INTERACT_ACTOR", "actorId": "NPC_SQ23_PROF_XU", "once": True}, [
        lock(), bgm("bgm_campus_morning"),
        banner("彩蛋支线 SQ23 · 徐教授的神秘算法", "1998年满分试卷里的惊天伏笔"),
        *dlg([
            ("nar", "校史馆后巷，脱离《天书OS》催眠恢复严厉本色的徐教授正推着眼镜焦急翻找公文包。"),
            ("xu", "angry", "方天涯！来得正好！刚才校园断网乱成一锅粥，我的手写《图论讲义》被一只发光怪鸟叼进操场星隙里了！限你十分钟帮我找回来，不然平时分扣光！"),
            ("fang", "shock", "遵命徐教授！为了平时分拼了！！"),
        ]),
        battle("B37", allow_flee=False, can_lose=False),
        *dlg([
            ("nar", "击退星隙怪鸟夺回讲义，一页泛黄的1998年《离散数学期末试卷》悄然滑落——卷首鲜红的【100分】，姓名栏赫然写着「苏星澜」！"),
            ("lu", "shock", "卧槽！！徐教授您当年竟然教过前任星君苏星澜？！而且还给了他满分？！"),
            ("xu", "sad", "……哼，那孩子是我从教三十年来最有灵气的学生。他当年在试卷背面画过一张「二十八节点动态图」，说绝不能让单点中心垄断全图自由度。可惜后来失踪了。"),
            ("xu", "normal", "方天涯，你小子虽然天天踩点进教室，但身上有股跟苏星澜很像的倔劲。这张「学分豁免护符」……咳，是加分证明拿着，别给计算机学院丢人！"),
            ("fang", "happy", "谢谢徐教授！！这辈子头一回从四大名捕手里拿到免挂科金牌！！"),
        ]),
        add_stat("humanity_spark", 4),
        add_bond("lu", 5),
        reward(gold=1800, star_stone=8, item_id="ITEM_PERM_ALL_1", qty=1),
        set_flag("sq23_done", True),
        adv_quest("SQ23", 3),
        unlock()
    ]))

    # SQ24: 免贵姓陆名仁嘉
    scripts.append(doc("SQ24_LURENJIA_SHOP", "SQ24", {"type": "INTERACT_ACTOR", "actorId": "NPC_SQ24_LURENJIA", "once": True}, [
        lock(), bgm("bgm_legacy_02_warm"),
        banner("情怀支线 SQ24 · 免贵姓陆名仁嘉", "四方镇谐音路人在现世开了剧本杀店"),
        *dlg([
            ("nar", "老城巷深处一家挂着「免贵姓陆名仁嘉沉浸式剧本杀」招牌的小店里，老板正抱着一摞古装剧本唉声叹气。"),
            ("lurenjia", "sad", "哎呀各位大侠救命！小人免贵姓陆，单名一个仁嘉——从星辰界四方镇一路卷到江海市开剧本杀店容易吗我？结果昨晚星隙漏风，把我店里演反派的NPC幽灵全放跑了！"),
            ("fang", "happy", "哈哈哈哈陆仁嘉！第一部四方镇经典谐音梗之王，连你都跨界创业啦？！"),
            ("wanqing", "smug", "行吧，帮路人甲大哥把跑丢的剧本杀怪抓回来，顺便赚点零花钱！"),
        ]),
        battle("B38", allow_flee=False, can_lose=False),
        *dlg([
            ("lurenjia", "happy", "太感谢诸位主角光环爆棚的大侠啦！这八千块谢礼外加本店终身VIP免单卡请务必收下！下次剧本杀缺凶手位记得来客串！"),
        ]),
        reward(gold=8000, star_stone=6, item_id="ITEM_BIG_HP_PILL", qty=3),
        set_flag("sq24_done", True),
        adv_quest("SQ24", 3),
        unlock()
    ]))

    # SQ25: 猫巷的午夜会议
    scripts.append(doc("SQ25_CAT_COUNCIL", "SQ25", {"type": "INTERACT_ACTOR", "actorId": "NPC_SQ25_CAT_COUNCIL", "once": True}, [
        lock(), bgm("bgm_night_market"),
        banner("趣味支线 SQ25 · 猫巷的午夜会议", "星瞳偷听流浪猫用修仙黑话开长老会"),
        *dlg([
            ("nar", "开启「星瞳视野」踏入银杏路天桥下猫巷，只见七八只毛色各异的流浪猫围坐成八卦阵，为首的大橘猫正严肃地甩着尾巴发言——"),
            ("xingnian", "smug", "「喵！据本座神识探查，昨晚偷袭便利店猫粮库房的并非黑猫长老，而是从下水道星隙钻出来的星隙鼠妖！谁愿领命护我猫巷灵脉？」", None, "大橘长老（星瞳同声传译）"),
            ("wanqing", "happy", "噗哈哈哈哈！开了星瞳居然还能听懂流浪猫用修仙黑话开会！大橘长老好可爱！！"),
            ("fang", "happy", "交给我们人类修士吧大橘长老！保证帮你们把偷猫粮的星隙鼠妖清理干净！"),
        ]),
        battle("B39", allow_flee=False, can_lose=False),
        *dlg([
            ("xingnian", "happy", "「喵呜！此子剑法不凡且深谙撸猫之道！赐汝等本猫巷珍藏多年的星辰灵丹一枚，今后途经天桥可免收小鱼干过路费！」", None, "大橘长老（星瞳同声传译）"),
            ("lu", "happy", "赚大了！白嫖一颗永久全属性强化灵丹，顺便撸了十把大橘肚皮！"),
        ]),
        add_stat("humanity_spark", 3),
        reward(gold=1200, star_stone=6, item_id="ITEM_PERM_ALL_1", qty=1),
        set_flag("sq25_done", True),
        adv_quest("SQ25", 3),
        unlock()
    ]))

    # SQ26: 星念的成长日记
    scripts.append(doc("SQ26_XINGNIAN_DIARY", "SQ26", {"type": "INTERACT_ACTOR", "actorId": "NPC_SQ26_XINGNIAN", "once": True}, [
        lock(), bgm("bgm_ending_peachblossom"),
        banner("温情支线 SQ26 · 星念的成长日记", "为未生小狐灵收集现世的五件小小奇迹"),
        *dlg([
            ("nar", "编辑部书桌上，胡惜雨珍藏的暖玉铃铛正发出柔和粉金光晕，里面沉睡的未生星灵小狐「<term id=\"GL_XINGNIAN\">星念</term>」轻轻蹭着玉壁。"),
            ("xiyu", "happy", "天哥，青儿，星念感应到了你们带来的现世奇物——糖葫芦的甜香、滨海海螺的潮声、银杏叶标本、老游戏卡带，还有大家在群聊里的欢笑声。"),
            ("wanqing", "happy", "小家伙好像在说，她迫不及待想快点出生，看看这个又吵又热闹的世界呢！"),
            ("xingnian", "happy", "（一阵清脆如银铃般的微弱心声在六人脑海同时响起：「爹爹、娘亲、青姨、叔叔阿姨们加油！星念给你们加满星轨连携能量！」）"),
            ("lu", "happy", "哇塞！！团队共鸣和星轨连携能量直接爆棚！为了这么可爱的小星念，天星岩一战咱们只许胜不许败！"),
        ]),
        add_bond("team", 10),
        add_bond("xiyu", 6),
        add_bond("wanqing", 6),
        add_stat("dual_harmony", 8),
        reward(gold=2000, star_stone=10, item_id="ITEM_PERM_ALL_2", qty=1),
        set_flag("sq26_done", True),
        adv_quest("SQ26", 3),
        unlock()
    ]))

    # SQ27: 青鸾的自由羽翼
    scripts.append(doc("SQ27_QINGLUAN_WINGS", "SQ27", {"type": "INTERACT_ACTOR", "actorId": "NPC_SQ27_LING_WINGS", "once": True}, [
        lock(), bgm("bgm_yaochi_war"),
        banner("救赎支线 SQ27 · 青鸾的自由羽翼", "粉碎仙籍枷锁，还青鸾一族蓝天"),
        *dlg([
            ("nar", "西玄山百年残宴台风声猎猎。凌霜华立于石柱阴影中，身后数十名青鸾族人正准备趁夜撤离西王母的监控结界。"),
            ("ling", "normal", "方天涯，你果然如约赶来了。西王母的巡天监刑卫已经察觉异动，只要挡住这波追兵，青鸾三百族人就能借星门安全迁往现世滨海！"),
            ("su", "smug", "以前在归墟你天天扣我年假，今天算我连本带利替你打掩护——别客气，打完记得请全队吃海鲜！"),
            ("ling", "happy", "一言为定！随我斩碎这最后的仙籍锁链！"),
        ]),
        battle("B40", allow_flee=False, can_lose=False),
        *dlg([
            ("nar", "无数青色光羽振翅冲破云层，向着辽阔自由的现世星门飞去。凌霜华深深向主角团鞠躬致意。"),
            ("ling", "happy", "大恩不言谢。瑶池禁殿的暗门与防御破绽我已全部标注在星图上——去吧，替苏星澜，也替所有渴望自由的人，赢下这一战！"),
        ]),
        set_flag("lingshuanghua_alive", True),
        add_stat("humanity_spark", 6),
        reward(gold=3000, star_stone=12, item_id="ITEM_FULL_MP_PILL", qty=2),
        set_flag("sq27_done", True),
        adv_quest("SQ27", 3),
        unlock()
    ]))

    # SQ28: 无尽星宿试炼（终局挑战 + 老陆彩蛋BOSS B47）
    scripts.append(doc("SQ28_ENDLESS_TRIAL", "SQ28", {"type": "INTERACT_ACTOR", "actorId": "NPC_SQ28_ENDLESS_TRIAL", "once": True}, [
        lock(), bgm("bgm_tianxingyan_final"),
        banner("终局试炼 SQ28 · 无尽星宿试炼", "开发者「老陆」亲自下场的硬核终极彩蛋战！"),
        *dlg([
            ("nar", "逆行通天阁顶层隐秘试炼塔星光璀璨。一道戴着复古代码眼镜、手握巨型机械键盘的神秘虚影正坐在主机椅上微笑等待。"),
            ("laolu", "smug", "欢迎来到隐藏彩蛋房！我是2012初代《星辰劫》的神秘开发者「老陆」！能打到这里，说明你不仅把装备和星宿构筑玩透了，连28宿和四象阵眼也都摸门清啦！"),
            ("lu", "shock", "二叔！！你怎么披着终极隐藏BOSS的血条坐在这里？！你这技能表里怎么还有「线上强制热更」啊？！"),
            ("laolu", "happy", "哈哈哈哈！作为献给所有硬核策略玩家的终极礼遇——接招吧！赢了我，就送你全游至高神话秘宝「未定义核心」与终极灵丹！"),
            ("fang", "smug", "全员满状态上阵！今天连开发者咱们都一起通关给你看！！"),
        ]),
        battle("B47", allow_flee=False, can_lose=False),
        *dlg([
            ("laolu", "happy", "服了服了！我的线上热更补丁居然被你们用星轨合击当场回滚了！！不愧是能够重写《天道之书》的满编小队！"),
            ("laolu", "normal", "谢谢你一路游玩至此——无论你是十几年前守在按键机前打通第一部的老朋友，还是今天第一次踏入江海市的新旅人，愿你现实中的每一次选择，都如星辰般自在璀璨！"),
        ]),
        add_bond("team", 15),
        reward(gold=9999, star_stone=28, item_id="ITEM_PERM_ALL_2", qty=2),
        set_flag("sq28_done", True),
        adv_quest("SQ28", 3),
        unlock()
    ]))

    return write_script_file("09_side_bonds_sq13_sq28.json", scripts)


def build_daily_quests():
    scripts = []

    # DQ01: 绝情奶茶试喝配料
    scripts.append(doc("DQ01_MILKTEA_DAILY", "DQ01", {"type": "INTERACT_ACTOR", "actorId": "NPC_DQ01_WANGRUOLI", "once": False}, [
        lock(), banner("日常委托 DQ01 · 绝情奶茶试喝配料", "零等待即时刷新 · 赚取星石与特调奶茶"),
        *dlg([
            ("ruoli", "happy", "哟，天涯来得正好！我刚研发了一款「星隙草药波波奶茶」新配方，正缺人帮忙试喝调比例顺便搬两箱灵草呢！"),
            ("wanqing", "happy", "试喝新口味我第一个举手！只要不放十倍苦瓜汁就行！"),
        ]),
        choice("选择协助王若离完成今日奶茶试喝委托的方式：", [
            opt("dq01_sweet", "建议加三分糖少冰配桂花蜜，主打现世大学生最爱口感！",
                effects=[reward(gold=600, star_stone=5, item_id="ITEM_TARO_MILKTEA", qty=2), adv_quest("DQ01", 3)],
                steps=dlg([
                    ("ruoli", "happy", "好主意！刚上架三分钟就卖爆了！这5颗星石和两杯刚做好的奶茶拿去补状态！"),
                ])),
            opt("dq01_herb", "加入少许醒神草药微苦回甘，做成早八续命爆款！",
                effects=[reward(gold=650, star_stone=5, item_id="ITEM_HERB_TEA", qty=2), adv_quest("DQ01", 3)],
                steps=dlg([
                    ("ruoli", "smug", "绝！江海大学熬夜写代码的同学们直接下单五十杯！报酬收好，随时欢迎再来打工！"),
                ])),
        ]),
        unlock()
    ]))

    # DQ02: 地铁夜班清障
    scripts.append(doc("DQ02_SUBWAY_DAILY", "DQ02", {"type": "INTERACT_ACTOR", "actorId": "NPC_DQ02_WEIYUEYAN", "once": False}, [
        lock(), banner("日常委托 DQ02 · 地铁夜班清障", "清理星隙游荡怪 · 丰厚经验与升级丹药"),
        *dlg([
            ("xx14", "normal", "方天涯，今晚七号线延长线又渗进来一批星隙游荡怪，快影响到明早头班车发车了！帮我一起清一波，报酬从优！"),
            ("fang", "smug", "没问题危月燕姐，顺手练级赚零花钱！"),
        ]),
        battle("B41", allow_flee=True, can_lose=True),
        *dlg([
            ("xx14", "happy", "漂亮！轨道畅通无阻！这是今天的夜班清障补贴和恢复丹药，收好！"),
        ]),
        reward(gold=800, star_stone=4, item_id="ITEM_BIG_HP_PILL", qty=2),
        adv_quest("DQ02", 3),
        unlock()
    ]))

    # DQ03: 星宿投喂快递单
    scripts.append(doc("DQ03_SNACK_DAILY", "DQ03", {"type": "INTERACT_ACTOR", "actorId": "NPC_DQ03_SHIHUOZHU", "once": False}, [
        lock(), banner("日常委托 DQ03 · 星宿投喂快递单", "给群里嘴馋星宿送现世零食 · 赚取零食大礼包"),
        *dlg([
            ("xx16", "happy", "方少侠！群里房日兔喊着要胡萝卜汁、娄金狗喊着要烤冷面、虚日鼠喊着要肥宅快乐水——帮我跑一趟星宿零食闪送呗！"),
            ("fang", "happy", "好嘞猪哥，咱们这群星宿一个比一个会享受现世美食！"),
        ]),
        choice("优先给哪组星宿派送今日特惠零食？", [
            opt("dq03_pack_a", "派送胡萝卜汁 + 冰可乐（房日兔 & 虚日鼠狂喜）",
                effects=[reward(gold=500, star_stone=4, item_id="ITEM_CARROT_DRINK", qty=2), adv_quest("DQ03", 3)],
                steps=dlg([
                    ("xx16", "happy", "五星好评秒到账！兔大姐还多塞了两瓶胡萝卜能量棒给你，快去星盘里投喂补AP吧！"),
                ])),
            opt("dq03_pack_b", "派送炭火烤五花 + 烤冷面（娄金狗 & 尾火虎狂喜）",
                effects=[reward(gold=500, star_stone=4, item_id="ITEM_ROAST_PORK", qty=2), adv_quest("DQ03", 3)],
                steps=dlg([
                    ("xx16", "happy", "香迷糊了！大金毛感动得直摇尾巴，多余两串烤五花归你啦！"),
                ])),
        ]),
        unlock()
    ]))

    # DQ04: 机房挖矿反制
    scripts.append(doc("DQ04_MINING_DAILY", "DQ04", {"type": "INTERACT_ACTOR", "actorId": "NPC_DQ04_XURISHU", "once": False}, [
        lock(), banner("日常委托 DQ04 · 机房挖矿反制", "击退归墟残余数据卫兵 · 高额金钱与强化金属"),
        *dlg([
            ("xx21", "angry", "气死本鼠了！归墟那帮残余傀儡半夜偷偷摸回云海机房挂脚本挖矿，害我打游戏延迟飙到460ms！天涯，帮我物理拔掉它们的网线！"),
            ("lu", "smug", "干掉高延迟罪魁祸首，义不容辞！"),
        ]),
        battle("B42", allow_flee=True, can_lose=True),
        *dlg([
            ("xx21", "happy", "延迟降回8ms啦！！这是从它们兜里缴获的高额悬赏金和精炼星金，拿去工坊强化武器吧！"),
        ]),
        reward(gold=1500, star_stone=5, item_id="MAT_GOLD_2", qty=3),
        adv_quest("DQ04", 3),
        unlock()
    ]))

    # DQ05: 鄷都错单纠偏
    scripts.append(doc("DQ05_FENGDU_DAILY", "DQ05", {"type": "INTERACT_ACTOR", "actorId": "NPC_DQ05_FENGDU_CLERK", "once": False}, [
        lock(), banner("日常委托 DQ05 · 鄷都错单纠偏", "清理幽冥乱流怪 · 顶级阴阳锻造素材"),
        *dlg([
            ("clerk", "sad", "方大侠救场呀！今天鄷都自助叫号机卡纸，几只幽冥乱流怪趁乱把排队的号码牌叼跑了！麻烦帮我们清一波乱流！"),
            ("su", "normal", "小事一桩，顺便赚点高阶星火碎片回去锻造神兵。"),
        ]),
        battle("B43", allow_flee=True, can_lose=True),
        *dlg([
            ("clerk", "happy", "太感谢了！叫号大屏恢复正常！这是阎罗殿财务处核发的顶级星火锻造素材和润元丹药！"),
        ]),
        reward(gold=1800, star_stone=6, item_id="MAT_STARFIRE_SHARD", qty=2),
        adv_quest("DQ05", 3),
        unlock()
    ]))

    # DQ06: 星隙寻宝雷达
    scripts.append(doc("DQ06_TREASURE_DAILY", "DQ06", {"type": "INTERACT_ACTOR", "actorId": "NPC_DQ06_FANGRITU", "once": False}, [
        lock(), banner("日常委托 DQ06 · 星隙寻宝雷达", "房日兔星瞳探宝 · 赢取珍稀灵丹与星石"),
        *dlg([
            ("xx00", "smug", "哼哼，本群主的耳朵雷达刚扫到江海市星隙里刷新了一批游离宝气！方天涯，选个方位开雷达扫宝，保证不走空！"),
        ]),
        choice("指挥房日兔将星隙寻宝雷达对准哪个方向？", [
            opt("dq06_campus", "扫描江海大学银杏林与星隙夹层（偏重回血回蓝补给）",
                effects=[reward(gold=1000, star_stone=6, item_id="ITEM_BIG_MP_PILL", qty=2), adv_quest("DQ06", 3)],
                steps=dlg([
                    ("xx00", "happy", "嘀嘀嘀——中大奖啦！挖出两瓶仙元散加六颗星石，全归咱们小队！"),
                ])),
            opt("dq06_rift", "深度扫描星隙深处高能点（偏重稀缺星动丹与强化星石）",
                effects=[reward(gold=1200, star_stone=8, item_id="ITEM_STAR_PILL_1", qty=1), adv_quest("DQ06", 3)],
                steps=dlg([
                    ("xx00", "happy", "哇塞欧皇附体！！扫出一颗星动丹外加八颗星石！记得随时再来找本大姐开雷达！"),
                ])),
        ]),
        unlock()
    ]))

    return write_script_file("10_daily_quests_dq01_dq06.json", scripts)


if __name__ == "__main__":
    n8 = build_side_xingxiu()
    n9 = build_side_bonds_and_lore()
    n10 = build_daily_quests()
    print("Side + Daily total lines:", n8 + n9 + n10)
