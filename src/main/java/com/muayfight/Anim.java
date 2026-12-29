package com.muayfight;

/** length = ความยาวท่า (tick), hit = tick ที่ทำดาเมจ (20 tick = 1 วินาที) */
public enum Anim {
    HOOK_L(4, 2),
    BODY_R(4, 2),
    KICK_L(5, 3),
    TAIL_R(8, 5),
    JAB(3, 2),
    ROUND_R(5, 3),
    GAZELLE(18, 12);

    public final int length;
    public final int hit;

    Anim(int length, int hit) {
        this.length = length;
        this.hit = hit;
    }
}
