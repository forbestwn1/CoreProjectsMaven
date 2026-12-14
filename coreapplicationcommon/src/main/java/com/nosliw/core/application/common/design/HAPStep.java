package com.nosliw.core.application.common.design;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.nosliw.common.constant.HAPAttribute;
import com.nosliw.common.constant.HAPEntityWithAttribute;
import com.nosliw.common.serialization.HAPSerializableImp;
import com.nosliw.common.serialization.HAPSerializationFormat;
import com.nosliw.common.serialization.HAPUtilityJson;

@HAPEntityWithAttribute
public class HAPStep extends HAPSerializableImp{

	@HAPAttribute
	public static final String STEPTYPE = "stepType";
	
	@HAPAttribute
	public static final String METADATA = "metaData";
	
	@HAPAttribute
	public static final String ALLCHANGE = "allChange";
	
	@HAPAttribute
	public static final String REQUESTCHANGE = "requestChange";
	
	private String m_stepType;
	
	private HAPMetadataStep m_metaData;
	
	private List<HAPChangeItem> m_requestChanges;
	
	//store all changes
	private List<HAPChangeItem> m_allChanages;
	
	public HAPStep() {
		this.m_requestChanges = new ArrayList<HAPChangeItem>();
		this.m_allChanages = new ArrayList<HAPChangeItem>();
	}
	
	public HAPStep(String stepType, HAPMetadataStep metaData) {
		this();
		this.m_stepType = stepType;
		this.m_metaData = metaData;
	}

	public void clear() {
		this.m_allChanages.clear();
		this.m_requestChanges.clear();
		this.m_metaData.clear();
	}

	public String getStepType() {   return this.m_stepType;     }
	public void setStepType(String type) {     this.m_stepType = type;       }
	
	public HAPMetadataStep getMetaData() {     return this.m_metaData;      }
	public void setMetaData(HAPMetadataStep metaData) {    this.m_metaData = metaData;     }
	
	public void addRequestChange(HAPChangeItem change) {    this.m_requestChanges.add(change);       }
	public void addAllChange(HAPChangeItem change) {    this.m_allChanages.add(change);       }
	
	public void addChanges(List<HAPChangeItem> requestChanges, List<HAPChangeItem> changes) {
		this.m_allChanages.addAll(changes);
		this.m_requestChanges.addAll(requestChanges);
	}
	
    public List<HAPChangeItem> getChanges() {    return this.m_allChanages;      }

	@Override
	protected void buildJsonMap(Map<String, String> jsonMap, Map<String, Class<?>> typeJsonMap){
		super.buildJsonMap(jsonMap, typeJsonMap);
		jsonMap.put(STEPTYPE, this.m_stepType);
		jsonMap.put(METADATA, this.m_metaData.toStringValue(HAPSerializationFormat.JSON));
		jsonMap.put(ALLCHANGE, HAPUtilityJson.buildJson(this.m_allChanages, HAPSerializationFormat.JSON));
		jsonMap.put(REQUESTCHANGE, HAPUtilityJson.buildJson(this.m_requestChanges, HAPSerializationFormat.JSON));
	}

}
