package com.nosliw.core.application.common.datapipe;

import java.util.Map;

import com.nosliw.common.interfac.HAPEntityOrReference;
import com.nosliw.common.parm.HAPParms;

public class HAPInstanceDataConnector {

	private String m_type;
	
	//input
	Map<String, HAPEntityOrReference> m_inputPortRef;
	
	//output
	Map<String, HAPInstanceDatapPortOutput> m_outputPorts;
	
	//configuration value
	HAPParms m_parms;
	
	
}
