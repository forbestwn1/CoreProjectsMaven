package com.nosliw.tool.brush.design;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.nosliw.common.constant.HAPAttribute;
import com.nosliw.common.constant.HAPEntityWithAttribute;
import com.nosliw.common.serialization.HAPManagerSerialize;
import com.nosliw.common.serialization.HAPSerializableImp;
import com.nosliw.common.serialization.HAPSerializationFormat;
import com.nosliw.core.application.common.brick.HAPIdBrick;
import com.nosliw.core.application.common.design.HAPMetadataStep;

@HAPEntityWithAttribute
public class HAPStoryBuilderResponseNew extends HAPSerializableImp{

	@HAPAttribute
	public static final String DESIGNID = "designId";

	@HAPAttribute
	public static final String STEPINFO = "stepInfo";

	private HAPIdBrick m_designId;
	
	private List<HAPMetadataStep> m_stepsInfo;
	
	public HAPStoryBuilderResponseNew(HAPIdBrick designId) {
		this.m_stepsInfo = new ArrayList<HAPMetadataStep>();
		this.m_designId = designId;
	}
	
	public void addStepInfo(HAPMetadataStep stepInfo) {		this.m_stepsInfo.add(stepInfo); 	}
	public List<HAPMetadataStep> getStepInfos(){     return this.m_stepsInfo;       }
	
	@Override
	protected void buildJsonMap(Map<String, String> jsonMap, Map<String, Class<?>> typeJsonMap){
		super.buildJsonMap(jsonMap, typeJsonMap);
		jsonMap.put(STEPINFO, HAPManagerSerialize.getInstance().toStringValue(this.m_stepsInfo, HAPSerializationFormat.JSON));
		jsonMap.put(DESIGNID, this.m_designId.toStringValue(HAPSerializationFormat.JSON));
	}
	
}
