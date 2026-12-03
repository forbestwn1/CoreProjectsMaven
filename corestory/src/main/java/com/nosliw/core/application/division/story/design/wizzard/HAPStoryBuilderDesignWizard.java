package com.nosliw.core.application.division.story.design.wizzard;

import java.util.ArrayList;
import java.util.List;

import org.json.JSONObject;

import com.nosliw.common.serialization.HAPServiceParseEntity;
import com.nosliw.core.application.division.story.design.HAPStoryBuilder;
import com.nosliw.core.application.division.story.design.HAPStoryBuilderRequest;
import com.nosliw.core.application.division.story.design.HAPStoryBuilderResponse;
import com.nosliw.core.application.division.story.design.HAPStoryBuilderResponseBuild;
import com.nosliw.core.application.division.story.design.HAPStoryBuilderResponseNew;
import com.nosliw.core.application.division.story.design.HAPStoryDesign;
import com.nosliw.core.application.division.story.design.HAPStoryDesignMetadataStep;
import com.nosliw.core.application.division.story.design.HAPStoryDesignMetadataStepEnd;

public abstract class HAPStoryBuilderDesignWizard implements HAPStoryBuilder{

	public static final String COMMAND_NEXT = "next";
	public static final String COMMAND_PREVIOUS = "previous";
	
	private HAPServiceParseEntity m_entityParseService;
	
	private HAPStoryWizzardDefinition m_wizzardDef;
	
	private String m_builderId;
	
	public HAPStoryBuilderDesignWizard(String builderId, HAPStoryWizzardDefinition wizzardDef, HAPServiceParseEntity entityParseService) {
		this.m_builderId = builderId;
		this.m_wizzardDef = wizzardDef;
		this.m_entityParseService = entityParseService;
	}
	
	@Override
	public String getBuilderId() {    return this.m_builderId;   }

	@Override
	public HAPStoryDesign initDesign(HAPStoryDesign design) {
		this.m_wizzardDef.initDesign(design);	
    	return design;
	}

	//return all steps
	@Override
	public HAPStoryDesign buildStory(HAPStoryDesign storyDesign, HAPStoryBuilderRequest changeRequest) {
        switch(changeRequest.getCommand()) {
        case COMMAND_PREVIOUS:
        	
        	//if no previous,
        	if(!storyDesign.isFirstStep()) {
            	//roll back current unfinished step, remove current step
            	storyDesign.removeStep();
        	}
        	
        	//for previous step, roll back changes in step, remove answer
        	storyDesign.rollBackStep();
        	
        	break;
        
        case COMMAND_NEXT:
        	
        	HAPStoryWizzardRequestDataNext nextRequestData = (HAPStoryWizzardRequestDataNext)this.m_entityParseService.parseEntityJSONExplicit((JSONObject)changeRequest.getRequestData(), HAPStoryWizzardRequestDataNext.ENTITYNAMEFORSERIALIZE);
        	
        	String requestStepName = nextRequestData.getStepData().getStepDefinition().getName();
        	while(!getCurrentStepName(storyDesign).equals(requestStepName)) {
        		//if request step name different from current step name, remove current step
            	storyDesign.removeStep();
        	}
        	
        	//rollback whatever applied on current step
        	storyDesign.rollBackStep();
        	
        	//if no previous, create a new step with question
        	this.m_wizzardDef.processNext(storyDesign, nextRequestData);
        	
        	break;
        }
		
		return storyDesign;
	}
	
	@Override
	public List<HAPStoryDesignMetadataStep> buildStepsInfo(HAPStoryDesign storyDesign){
		List<HAPStoryDesignMetadataStep> out = new ArrayList<HAPStoryDesignMetadataStep>();
		this.buildStepInfo(storyDesign, m_wizzardDef, out);
		return out;
	}

	private String getCurrentStepName(HAPStoryDesign storyDesign) {
		return ((HAPStoryDesignMetadataStepWizard)storyDesign.getCurrentStep().getMetaData()).getStepDefinition().getName();
	}
	
	private HAPStoryBuilderResponse createResponseBuild(HAPStoryDesign storyDesign) {
		HAPStoryBuilderResponse out = new HAPStoryBuilderResponse(storyDesign.getBrickId());
		this.buildStepInfo(storyDesign, m_wizzardDef, out.getStepInfos());
		out.setCurrentSetp(storyDesign.getCurrentStepIndex());
		return out;
	}
	
	private HAPStoryBuilderResponseBuild createResultBuild(HAPStoryDesign storyDesign) {
		HAPStoryBuilderResponseBuild out = new HAPStoryBuilderResponseBuild();
		out.setCurrentSetp(storyDesign.getCurrentStepIndex());
		this.buildStepInfo(storyDesign, m_wizzardDef, out.getStepInfos());
		return out;
	}
	
	private HAPStoryBuilderResponseNew createResultNew(HAPStoryDesign storyDesign) {
		HAPStoryBuilderResponseNew out = new HAPStoryBuilderResponseNew(storyDesign.getBrickId());
		this.buildStepInfo(storyDesign, m_wizzardDef, out.getStepInfos());
		return out;
	}
	
	private void buildStepInfo(HAPStoryDesign storyDesign, HAPStoryWizzardDefinition m_wizzardDef, List<HAPStoryDesignMetadataStep> steInfos) {
		for(int i=0; i<m_wizzardDef.getStepsDefinition().size(); i++) {
			steInfos.add(new HAPStoryDesignMetadataStepWizard(m_wizzardDef.getStepsDefinition().get(i)));
		}
		steInfos.add(new HAPStoryDesignMetadataStepEnd());
		
		List<HAPStoryDesignMetadataStep> existingStepInfos = storyDesign.getStepInfos();
		for(int i=0; i<existingStepInfos.size(); i++) {
			steInfos.set(i, existingStepInfos.get(i));
		}
	}
	
}
