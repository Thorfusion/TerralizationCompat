package com.thorfusion.terralizationcompat.client;

import com.gtnewhorizons.angelica.glsm.backend.BackendManager;
import net.coderbot.iris.Iris;
import net.irisshaders.iris.api.v0.IrisApi;

/** Keep optional renderer classes out of the vanilla rendering path. */
final class AngelicaState {
    private AngelicaState() {}

    static String unavailable() {
        if (BackendManager.RENDER_BACKEND.isSDLGPU()) return "Angelica SDL GPU backend";
        if (Iris.getCurrentPack().isPresent() || IrisApi.getInstance().isShaderPackInUse()) return "shader pack active";
        return null;
    }
}
