package com.nosliw.core.application.division.story.design;

import java.util.List;

import org.springframework.stereotype.Component;

//stateless
//   update design according to change request
@Component
public interface HAPStoryBuilder {

	String getBuilderId();
	
	HAPStoryDesign initDesign(HAPStoryDesign design);
	
	//design story according to change
	//   storyDesign: current design
	//   change : change
	//out: design after change
	HAPStoryDesign buildStory(HAPStoryDesign storyDesign, HAPStoryBuilderRequest changeRequest);

	List<HAPStoryDesignMetadataStep> buildStepsInfo(HAPStoryDesign storyDesign);
	
}
