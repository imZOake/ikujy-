package com.blueanim.core;

/** Everything a renderer needs to draw one frame: 2D underlay, 3D mesh with camera, 2D overlay. */
public final class FrameScene {
    public final Overlay under = new Overlay();
    public final Overlay over = new Overlay();
    public final Mesh world = new Mesh();
    public boolean has3D;
    /** projection * view, column-major, ready for the GPU. */
    public M4 projView = new M4();
    public M4 view = new M4();
    public V3 eye = new V3();
    public float fov = 70f;
    public float aspect = 16f / 9f;
    public boolean slimSkin;
}
