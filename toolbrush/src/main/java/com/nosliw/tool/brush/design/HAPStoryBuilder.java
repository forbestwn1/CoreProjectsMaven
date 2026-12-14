package com.nosliw.tool.brush.design;

import java.util.List;

import org.springframework.stereotype.Component;

import com.nosliw.core.application.common.design.HAPMetadataStep;

//stateless
//   update design according to change request
@Component
public interface HAPStoryBuilder {

	String getBuilderId();
	
	HAPBrushDesign initDesign(HAPBrushDesign design);
	
	//design story according to change
	//   storyDesign: current design
	//   change : change
	//out: design after change
	HAPBrushDesign buildStory(HAPBrushDesign storyDesign, HAPStoryBuilderRequest changeRequest);

	List<HAPMetadataStep> buildStepsInfo(HAPBrushDesign storyDesign);
	
}
