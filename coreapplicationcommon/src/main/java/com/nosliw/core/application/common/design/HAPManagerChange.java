package com.nosliw.core.application.common.design;

import java.util.List;

public interface HAPManagerChange {

	void revertChange(HAPStory story, List<HAPChangeItem> changeItems);
	
	//apply change, not triggured extend changes to story
	void applyChanges(HAPStory story, List<HAPChangeItem> changeItems);

	//apply change and triggued extend changes to story
	//allChanges : story all changes
	void applyChanges(HAPStory story, List<HAPChangeItem> changeItems, List<HAPChangeItem> allChanges);
	
	//apply change, not triggured extend changes to story
	void applyChange(HAPStory story, HAPChangeItem changeItem);
	
	//apply change and triggued extend changes to story
	//allChanges : story all changes
	void applyChange(HAPStory story, HAPChangeItem change, List<HAPChangeItem> allChanges);
	
}
