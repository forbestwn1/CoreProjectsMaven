package com.nosliw.tool.datapipe;

import java.util.Map;

import com.nosliw.common.interfac.HAPEntityOrReference;

public interface HAPWithDataPortInput {

	Map<String, HAPEntityOrReference> getInputPortRefs();

}
