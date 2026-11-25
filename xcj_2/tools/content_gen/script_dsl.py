# -*- coding: utf-8 -*-
"""Compact DSL helpers for authoring rich, validated XCJ2 ScriptDocuments."""
import json
import os

ROOT = r"D:\ccode\xcj\xcj_2\app\src\main\assets\game_data\scripts"

# Canonical speaker -> (display_name, portrait_key, default_side)
CAST = {
    "fang": ("方天涯", "hero_fang", "LEFT"),
    "wanqing": ("叶婉青", "hero_wanqing", "RIGHT"),
    "xiyu": ("胡惜雨", "hero_xiyu", "RIGHT"),
    "lu": ("陆知远", "hero_lu", "LEFT"),
    "mu": ("慕云峰", "hero_muyunfeng", "LEFT"),
    "su": ("苏见微", "hero_su", "LEFT"),
    "ling": ("凌霜华", "npc_ling", "RIGHT"),
    "emperor": ("仙帝", "npc_emperor", "RIGHT"),
    "suxinglan": ("苏星澜", "npc_suxinglan", "RIGHT"),
    "xu": ("徐教授", "npc_xu", "RIGHT"),
    "queen": ("西王母", "npc_queen", "RIGHT"),
    "qingning": ("胡清凝", "npc_qingning", "RIGHT"),
    "ruoli": ("王若离", "npc_wangruoli", "RIGHT"),
    "yuelan": ("仇月岚", "npc_qiuyuelan", "RIGHT"),
    "xuanmingzi": ("轩明子", "npc_xuanmingzi", "RIGHT"),
    "guci": ("归墟执事·顾辞", "npc_guci", "RIGHT"),
    "laolu": ("老陆", "npc_laolu", "RIGHT"),
    "foxking": ("九尾狐王·胡翌晨", "npc_laolu", "RIGHT"),
    "yanluo": ("阎罗王", "npc_laolu", "RIGHT"),
    "clerk": ("店员", "npc_clerk", "RIGHT"),
    "lurenjia": ("陆仁嘉", "npc_clerk", "RIGHT"),
    "xingnian": ("星念", "npc_xingnian", "RIGHT"),
    # 28 XingXiu
    "xx00": ("房日兔", "xx_xx00", "RIGHT"),
    "xx01": ("娄金狗", "xx_xx01", "RIGHT"),
    "xx02": ("毕月乌", "xx_xx02", "RIGHT"),
    "xx03": ("箕水豹", "xx_xx03", "RIGHT"),
    "xx04": ("尾火虎", "xx_xx04", "RIGHT"),
    "xx05": ("氐土貉", "xx_xx05", "RIGHT"),
    "xx06": ("参水猿", "xx_xx06", "RIGHT"),
    "xx07": ("昴日鸡", "xx_xx07", "RIGHT"),
    "xx08": ("心月狐", "xx_xx08", "RIGHT"),
    "xx09": ("觜火猴", "xx_xx09", "RIGHT"),
    "xx10": ("亢金龙", "xx_xx10", "RIGHT"),
    "xx11": ("奎木狼", "xx_xx11", "RIGHT"),
    "xx12": ("胃土雉", "xx_xx12", "RIGHT"),
    "xx13": ("角木蛟", "xx_xx13", "RIGHT"),
    "xx14": ("危月燕", "xx_xx14", "RIGHT"),
    "xx15": ("井木犴", "xx_xx15", "RIGHT"),
    "xx16": ("室火猪", "xx_xx16", "RIGHT"),
    "xx17": ("翼火蛇", "xx_xx17", "RIGHT"),
    "xx18": ("斗木獬", "xx_xx18", "RIGHT"),
    "xx19": ("星日马", "xx_xx19", "RIGHT"),
    "xx20": ("张月鹿", "xx_xx20", "RIGHT"),
    "xx21": ("虚日鼠", "xx_xx21", "RIGHT"),
    "xx22": ("壁水貐", "xx_xx22", "RIGHT"),
    "xx23": ("柳土獐", "xx_xx23", "RIGHT"),
    "xx24": ("牛金牛", "xx_xx24", "RIGHT"),
    "xx25": ("鬼金羊", "xx_xx25", "RIGHT"),
    "xx26": ("女土蝠", "xx_xx26", "RIGHT"),
    "xx27": ("轸水蚓", "xx_xx27", "RIGHT"),
}


def say(who, text, emotion="normal", speaker=None, side=None, tags=None):
    name, portrait, def_side = CAST[who]
    st = {
        "op": "SAY",
        "speaker": speaker or name,
        "portrait": portrait,
        "emotion": emotion,
        "side": side or def_side,
        "text": text,
    }
    if tags:
        st["glossaryTags"] = list(tags)
    return st


def nar(text):
    return {"op": "NARRATOR", "text": text}


def dlg(lines):
    """Shorthand: list of tuples ('nar', text) or (who, emotion, text) or (who, emotion, text, tags) or raw step dicts."""
    out = []
    for item in lines:
        if isinstance(item, dict):
            out.append(item)
        elif item[0] == "nar":
            out.append(nar(item[1]))
        elif len(item) == 3:
            out.append(say(item[0], item[2], emotion=item[1]))
        elif len(item) == 4:
            out.append(say(item[0], item[2], emotion=item[1], tags=item[3]))
        elif len(item) == 5:
            out.append(say(item[0], item[2], emotion=item[1], tags=item[3], speaker=item[4]))
        else:
            raise ValueError(f"Bad line tuple: {item}")
    return out


def lock():
    return {"op": "LOCK_INPUT"}


def unlock():
    return {"op": "UNLOCK_INPUT"}


def bgm(bgm_id):
    return {"op": "PLAY_BGM", "bgmId": bgm_id}


def sfx(sfx_id):
    return {"op": "PLAY_SFX", "sfxId": sfx_id}


def shake(intensity=9, duration_ms=350):
    return {"op": "CAM_SHAKE", "intensity": intensity, "durationMs": duration_ms}


def pulse(effect="STAR_RIFT_GLITCH", duration_ms=450):
    return {"op": "SHADER_PULSE", "effect": effect, "durationMs": duration_ms}


def banner(title, subtitle=None):
    d = {"op": "SHOW_BANNER", "bannerTitle": title}
    if subtitle:
        d["bannerSubtitle"] = subtitle
    return d


def set_flag(key, val=True):
    return {"op": "SET_FLAG", "key": key, "boolValue": val}


def add_bond(hero_id, delta):
    return {"op": "ADD_BOND", "heroId": hero_id, "delta": delta}


def add_stat(key, delta):
    return {"op": "ADD_STAT", "key": key, "delta": delta}


def add_hero(hero_id, min_lv=None):
    d = {"op": "ADD_HERO", "heroId": hero_id}
    if min_lv is not None:
        d["minLevel"] = min_lv
    return d


def grant_xx(xx_id):
    return {"op": "GRANT_XINGXIU", "xingXiuId": xx_id}


def reward(gold=0, star_stone=0, item_id=None, qty=1):
    d = {"op": "GRANT_REWARD", "gold": gold, "starStone": star_stone}
    if item_id:
        d["itemId"] = item_id
        d["qty"] = qty
    return d


def battle(battle_id, allow_flee=False, can_lose=False):
    return {"op": "START_BATTLE", "battleId": battle_id, "allowFlee": allow_flee, "canLose": can_lose}


def adv_quest(quest_id, to_stage):
    return {"op": "ADVANCE_QUEST", "questId": quest_id, "toStage": to_stage}


def trigger_chat(chat_id, mode="NOTIFY_BADGE"):
    return {"op": "TRIGGER_PHONE_CHAT", "chatId": chat_id, "mode": mode}


def call_script(target_id):
    return {"op": "CALL_SCRIPT", "targetScriptId": target_id}


def unlock_ending(ending_id):
    return {"op": "UNLOCK_ENDING", "endingId": ending_id}


def roll_credits(ending_id=None):
    d = {"op": "ROLL_CREDITS"}
    if ending_id:
        d["endingId"] = ending_id
    return d


def choice(prompt, options):
    return {"op": "CHOICE", "prompt": prompt, "options": options}


def opt(oid, text, effects=None, steps=None, condition=None):
    d = {"id": oid, "text": text, "effects": effects or [], "steps": steps or []}
    if condition:
        d["condition"] = condition
    return d


def if_step(cond, then_steps, else_steps=None):
    return {"op": "IF", "condition": cond, "thenSteps": then_steps, "elseSteps": else_steps or []}


def doc(script_id, chapter, trigger, steps):
    return {"scriptId": script_id, "chapter": chapter, "trigger": trigger, "steps": steps}


def count_lines_in_steps(steps):
    c = 0
    for s in steps:
        if s.get("op") in ("SAY", "NARRATOR"):
            c += 1
        c += count_lines_in_steps(s.get("thenSteps", []))
        c += count_lines_in_steps(s.get("elseSteps", []))
        c += count_lines_in_steps(s.get("actions", []))
        for v in s.get("cases", {}).values():
            c += count_lines_in_steps(v)
        for o in s.get("options", []):
            c += count_lines_in_steps(o.get("effects", []))
            c += count_lines_in_steps(o.get("steps", []))
    return c


def write_script_file(filename, docs):
    os.makedirs(ROOT, exist_ok=True)
    full = os.path.join(ROOT, filename)
    with open(full, "w", encoding="utf-8") as f:
        json.dump(docs, f, ensure_ascii=False, indent=2)
    lines = sum(count_lines_in_steps(d["steps"]) for d in docs)
    print(f"Wrote {filename}: {len(docs)} scripts, {lines} dialogue/narrator lines.")
    return lines
