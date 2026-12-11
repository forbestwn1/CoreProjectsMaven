package com.nosliw.tool.brush.design.wizzard;

import java.util.List;

import com.nosliw.common.utils.HAPConstantShared;
import com.nosliw.tool.brush.design.HAPBrushDesign;

public abstract class HAPStoryWizzardDefinition {

	abstract public List<HAPStoryWizzardStepDefinition> getStepsDefinition();
	
	abstract public void initDesign(HAPBrushDesign design);
	
	//error: attach error to answer
	//next : next step name, question
	abstract public void processNext(HAPBrushDesign storyDesign, HAPStoryWizzardRequestDataNext request);
	
    protected void newStep(HAPBrushDesign design, HAPStoryDesignMetadataStepWizard stepMetaData) {
    	
		design.newStep(stepMetaData);

		//assign id to each questionair
		this.assignIdToQuestionair(design, stepMetaData.getQuestionair());
    }

    private void assignIdToQuestionair(HAPBrushDesign storyDesign, HAPStoryWizzardQuestionair questionair) {
    	questionair.setId(storyDesign.generateId());
    	
    	String qType = questionair.getType();
    	if(qType.equals(HAPConstantShared.STORYDESIGN_QUESTIONTYPE_GROUP)) {
    		HAPStoryWizzardQuestionairGroup groupQ = (HAPStoryWizzardQuestionairGroup)questionair;
    		for(HAPStoryWizzardQuestionair item : groupQ.getItems()) {
    			assignIdToQuestionair(storyDesign, item);
    		}
    	}
    }
}
