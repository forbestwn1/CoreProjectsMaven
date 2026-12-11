package com.nosliw.tool.datapipe;

import java.util.Map;

import com.nosliw.core.application.common.datadefinition.HAPDataDefinitionReadonly;
import com.nosliw.core.application.common.datadefinition.HAPDataDefinitionWritableWithInit;

public class HAPDatapPort {

	String m_type;
	
	//input (provided by user)
	Map<String, HAPDataDefinitionWritableWithInit> m_inPutDataDefinition;
	
	
	//output ()
	Map<String, HAPDataDefinitionReadonly> m_outPutDataDefinition;
	
}
