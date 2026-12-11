package com.nosliw.tool.brush.design;

import org.json.JSONArray;
import org.json.JSONObject;

import com.nosliw.common.serialization.HAPSerializationFormat;
import com.nosliw.common.serialization.HAPServiceParseEntity;
import com.nosliw.core.application.common.brick.HAPIdBrickType;
import com.nosliw.tool.brush.definition.HAPStoryUtilityStoryParse;
import com.nosliw.tool.brush.design.change.HAPStoryChangeItem;
import com.nosliw.tool.brush.design.change.HAPStoryManagerChange;

public class HAPStoryDesignUtilityParse {

	public static HAPBrushDesign parseStoryDesign(String content, HAPServiceParseEntity entityParseService, HAPStoryManagerChange changeMan) {
		HAPBrushDesign out = new HAPBrushDesign(changeMan);
		
		JSONObject designJsonObj = new JSONObject(content);
		
		out.buildEntityInfoByJson(designJsonObj);
		
		Object rootBrickTypeObj = designJsonObj.opt(HAPBrushDesign.ROOTBRICKTYPE);
		if(rootBrickTypeObj!=null) {
			HAPIdBrickType rootBrickType = new HAPIdBrickType();
			rootBrickType.buildObject(rootBrickTypeObj, HAPSerializationFormat.JSON);
			out.setRootBrickType(rootBrickType);
		}

		out.setOwner((String)designJsonObj.opt(HAPBrushDesign.OWNER));

		out.setBuilderId(designJsonObj.getString(HAPBrushDesign.BUILDERID));

		out.setStory(HAPStoryUtilityStoryParse.parseStory(designJsonObj.getJSONObject(HAPBrushDesign.STORY), entityParseService));

		JSONObject initStepJson = designJsonObj.getJSONObject(HAPBrushDesign.INITSTEP);
		HAPStoryDesignStep initStep = parseDesignStep(initStepJson, entityParseService);
		out.setInitStep(initStep);
		
		JSONArray stepJsonArray = designJsonObj.optJSONArray(HAPBrushDesign.STEP);
		if(stepJsonArray!=null) {
			for(int i=0; i<stepJsonArray.length(); i++) {
				HAPStoryDesignStep step = parseDesignStep(stepJsonArray.getJSONObject(i), entityParseService);
				out.addStep(step);
			}
		}
		
		return out;
	}
	
	private static HAPStoryDesignStep parseDesignStep(JSONObject stepJsonObj, HAPServiceParseEntity entityParseService) {
		HAPStoryDesignStep out = new HAPStoryDesignStep();
		
		out.setStepType(stepJsonObj.getString(HAPStoryDesignStep.STEPTYPE));
		
		JSONObject metaDataJsonObj = stepJsonObj.optJSONObject(HAPStoryDesignStep.METADATA);
		if(metaDataJsonObj!=null) {
			out.setMetaData((HAPStoryDesignMetadataStep)entityParseService.parseEntityJSONImplicitAttribute(metaDataJsonObj, HAPStoryDesignMetadataStep.TYPE, HAPStoryDesignMetadataStep.PARSABLEENTITYDOMAIN));
		}
		
		JSONArray requestChangesJsonArray = stepJsonObj.optJSONArray(HAPStoryDesignStep.REQUESTCHANGE);
		if(requestChangesJsonArray!=null) {
			for(int i=0; i<requestChangesJsonArray.length(); i++) {
				out.addRequestChange((HAPStoryChangeItem)entityParseService.parseEntityJSONImplicitAttribute(requestChangesJsonArray.getJSONObject(i), HAPStoryChangeItem.CHANGETYPE, HAPStoryChangeItem.PARSABLEENTITYDOMAIN));
			}
		}
		
		JSONArray allChangesJsonArray = stepJsonObj.optJSONArray(HAPStoryDesignStep.ALLCHANGE);
		if(allChangesJsonArray!=null) {
			for(int i=0; i<allChangesJsonArray.length(); i++) {
				out.addAllChange((HAPStoryChangeItem)entityParseService.parseEntityJSONImplicitAttribute(allChangesJsonArray.getJSONObject(i), HAPStoryChangeItem.CHANGETYPE, HAPStoryChangeItem.PARSABLEENTITYDOMAIN));
			}
		}
		
		return out;
	}
	
}
