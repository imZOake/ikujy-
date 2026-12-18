package com.blueanim.core;

/** Draw order for 3D batches. OPAQUE/SKIN write depth; ALPHA/ADD only test it. */
public enum Layer { OPAQUE, SKIN, ALPHA, ADD }
