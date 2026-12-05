package com.nosliw.core.application.common.manual;

import com.nosliw.core.application.common.brick.HAPBundleForBrick;
import com.nosliw.core.runtime.HAPRuntimeInfo;

public interface HAPManualCompiler {

	HAPBundleForBrick compileToBundle(HAPManualContentProvider contentProvider, HAPRuntimeInfo runtimeInfo);

}
