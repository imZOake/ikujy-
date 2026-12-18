package com.blueanim.core;

/** Rigid-limb pose in degrees. Limb "fwd" swings toward the way the character faces. */
public final class Pose {
    public float headPitch, headYaw, headRoll;       // pitch: + looks down
    public float bodyLean, bodyTwist, bodyRoll;      // lean: + bends forward
    public float rArmFwd, rArmOut, lArmFwd, lArmOut; // out: away from the body
    public float rLegFwd, rLegOut, lLegFwd, lLegOut;
    public float drop;                               // hips drop (blocks), for crouching

    public Pose copy() {
        Pose p = new Pose();
        p.headPitch = headPitch; p.headYaw = headYaw; p.headRoll = headRoll;
        p.bodyLean = bodyLean; p.bodyTwist = bodyTwist; p.bodyRoll = bodyRoll;
        p.rArmFwd = rArmFwd; p.rArmOut = rArmOut; p.lArmFwd = lArmFwd; p.lArmOut = lArmOut;
        p.rLegFwd = rLegFwd; p.rLegOut = rLegOut; p.lLegFwd = lLegFwd; p.lLegOut = lLegOut;
        p.drop = drop;
        return p;
    }

    public static Pose lerp(Pose a, Pose b, float t) {
        Pose p = new Pose();
        p.headPitch = Ease.lerp(a.headPitch, b.headPitch, t); p.headYaw = Ease.lerp(a.headYaw, b.headYaw, t);
        p.headRoll = Ease.lerp(a.headRoll, b.headRoll, t);
        p.bodyLean = Ease.lerp(a.bodyLean, b.bodyLean, t); p.bodyTwist = Ease.lerp(a.bodyTwist, b.bodyTwist, t);
        p.bodyRoll = Ease.lerp(a.bodyRoll, b.bodyRoll, t);
        p.rArmFwd = Ease.lerp(a.rArmFwd, b.rArmFwd, t); p.rArmOut = Ease.lerp(a.rArmOut, b.rArmOut, t);
        p.lArmFwd = Ease.lerp(a.lArmFwd, b.lArmFwd, t); p.lArmOut = Ease.lerp(a.lArmOut, b.lArmOut, t);
        p.rLegFwd = Ease.lerp(a.rLegFwd, b.rLegFwd, t); p.rLegOut = Ease.lerp(a.rLegOut, b.rLegOut, t);
        p.lLegFwd = Ease.lerp(a.lLegFwd, b.lLegFwd, t); p.lLegOut = Ease.lerp(a.lLegOut, b.lLegOut, t);
        p.drop = Ease.lerp(a.drop, b.drop, t);
        return p;
    }

    // ---- presets ----
    public static final Pose STAND = new Pose();

    public static final Pose KICK_WINDUP = make(p -> {
        p.rLegFwd = -55; p.lLegFwd = 8; p.rArmFwd = 35; p.lArmFwd = -45; p.lArmOut = 25; p.bodyLean = 8; p.bodyTwist = -10; p.headPitch = 10;
    });
    public static final Pose KICK_THROUGH = make(p -> {
        p.rLegFwd = 95; p.lLegFwd = -12; p.rArmFwd = -50; p.rArmOut = 35; p.lArmFwd = 55; p.lArmOut = 40; p.bodyLean = -10; p.bodyTwist = 14; p.headPitch = 12;
    });
    public static final Pose FOLLOW = make(p -> {
        p.rLegFwd = 60; p.rLegOut = 12; p.lLegFwd = -20; p.rArmFwd = -30; p.rArmOut = 55; p.lArmFwd = 25; p.lArmOut = 60; p.bodyLean = 12; p.bodyTwist = 25; p.headPitch = 5;
    });
    public static final Pose LEAN_KICK = make(p -> {
        p.rLegFwd = 70; p.rLegOut = 20; p.lLegFwd = -25; p.lLegOut = 8; p.rArmFwd = -35; p.rArmOut = 70; p.lArmFwd = 40; p.lArmOut = 50;
        p.bodyLean = 24; p.bodyRoll = -14; p.headPitch = 18; p.drop = 0.12f;
    });
    public static final Pose AURA = make(p -> {
        p.lArmOut = 55; p.rArmOut = 55; p.lArmFwd = -15; p.rArmFwd = -15; p.lLegOut = 12; p.rLegOut = 12; p.headPitch = -12; p.bodyLean = -4;
    });
    public static final Pose CROUCH = make(p -> {
        p.drop = 0.45f; p.bodyLean = 38; p.rLegFwd = 75; p.lLegFwd = 75; p.rArmFwd = 40; p.lArmFwd = 40; p.headPitch = 5;
    });
    public static final Pose LEAP = make(p -> {
        p.rArmFwd = -150; p.lArmFwd = -150; p.rArmOut = 22; p.lArmOut = 22; p.rLegFwd = -25; p.lLegFwd = 30; p.rLegOut = 12; p.lLegOut = 12; p.headPitch = -18; p.bodyLean = -8;
    });
    public static final Pose SPRAWL = make(p -> {
        p.rArmFwd = -90; p.rArmOut = 35; p.lArmFwd = 20; p.lArmOut = 30; p.rLegOut = 14; p.lLegOut = 6; p.headPitch = 15; p.headRoll = 10;
    });

    public interface Setup { void apply(Pose p); }
    public static Pose make(Setup s) { Pose p = new Pose(); s.apply(p); return p; }
}
