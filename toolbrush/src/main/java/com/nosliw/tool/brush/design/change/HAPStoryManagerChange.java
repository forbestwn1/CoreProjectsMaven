package com.nosliw.tool.brush.design.change;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;

import com.nosliw.common.path.HAPPath;
import com.nosliw.common.utils.HAPConstantShared;
import com.nosliw.core.application.common.design.HAPChangeItem;
import com.nosliw.core.application.common.design.HAPElement;
import com.nosliw.core.application.common.design.HAPManagerChange;
import com.nosliw.core.application.common.design.HAPStory;
import com.nosliw.core.application.common.design.HAPStoryAlias;
import com.nosliw.tool.brush.definition.HAPStoryChildElement;
import com.nosliw.tool.brush.definition.HAPStoryContainerChildrenElementsWrapper;
import com.nosliw.tool.brush.definition.HAPStoryElement;
import com.nosliw.tool.brush.definition.HAPStoryRunnable;
import com.nosliw.tool.brush.definition.HAPStoryStory;

@Component
public class HAPStoryManagerChange implements HAPManagerChange{

	@Override
	public void revertChange(HAPStory story, List<HAPChangeItem> changeItems) {
		//apply in revert sequence
	    for(int i=changeItems.size()-1; i>=0; i--) {
	    	for(HAPChangeItem changeItem : changeItems.get(i).getRevertChanges()) {
		    	applySingleChange(story, changeItem, null, false);
	    	}
	    }
	}
	
	//apply change, not triggured extend changes to story
	@Override
	public void applyChanges(HAPStory story, List<HAPChangeItem> changeItems) {
		for(HAPChangeItem change : changeItems) {
			applyChange(story, change);
		}
	}

	//apply change and triggued extend changes to story
	//allChanges : story all changes
	@Override
	public void applyChanges(HAPStory story, List<HAPChangeItem> changeItems, List<HAPChangeItem> allChanges) {
		for(HAPChangeItem change : changeItems) {
			applyChange(story, change, allChanges);
		}
	}
	
	//apply change, not triggured extend changes to story
	@Override
	public void applyChange(HAPStory story, HAPChangeItem changeItem) {
		applySingleChange(story, changeItem, null, true);
	}
	
	//apply change and triggued extend changes to story
	//allChanges : story all changes
	@Override
	public void applyChange(HAPStory story, HAPChangeItem change, List<HAPChangeItem> allChanges) {
		allChanges.add(change);
		
		List<HAPChangeItem> extendChanges = new ArrayList<HAPChangeItem>();
		applySingleChange(story, change, extendChanges, true);
		
		for(HAPChangeItem extendChange : extendChanges) {
			applyChange(story, extendChange, allChanges);
		}
	}	
	
	
	
	
	
	//apply change to story
	//     extendedChanges :  sometimes, one change may trigue more extend changes
	//     saveRevert : whether save revert information when apply change.
	//return story element related with change
	private void applySingleChange(HAPStory story, HAPChangeItem changeItem, List<HAPChangeItem> extendChanges, boolean saveRevert) {
		String changeType = changeItem.getChangeType();
		if(changeType.equals(HAPConstantShared.STORYDESIGN_CHANGETYPE_ELEMENT_NEW)) {
			HAPStoryChangeItemElementNew changeNew = (HAPStoryChangeItemElementNew)changeItem;
			HAPElement element = changeNew.getElement();
			HAPStoryAlias alias = changeNew.getAlias();
			element = (HAPStoryElement)story.addElement(element, alias);
			changeNew.setElement(element);
			//revert changes info
			if(ifRevertable(saveRevert, changeItem)) {
				List<HAPChangeItem> revertChanges =new ArrayList<HAPChangeItem>();
				revertChanges.add(new HAPStoryChangeItemElementDelete(element.getElementId()));
				changeItem.setRevertChanges(revertChanges);
			}
		}		
		else if(changeType.equals(HAPConstantShared.STORYDESIGN_CHANGETYPE_ELEMENT_DELETE)) {
			HAPStoryChangeItemElementDelete changeDelete = (HAPStoryChangeItemElementDelete)changeItem;
			HAPStoryAlias alias = story.getElementAlias(changeDelete.getTargetElementId());
			HAPStoryElement element = (HAPStoryElement)story.deleteElement(changeDelete.getTargetElementId());
			//revert changes info
			if(ifRevertable(saveRevert, changeItem)) {
				List<HAPChangeItem> revertChanges = new ArrayList<HAPChangeItem>();
				revertChanges.add(new HAPStoryChangeItemElementNew(element, alias));
				changeItem.setRevertChanges(revertChanges);
			}
		}
		else if(changeType.equals(HAPConstantShared.STORYDESIGN_CHANGETYPE_CONNECTION_NEW)) {
			HAPStoryChangeItemConnectionNew changeConnectionNew = (HAPStoryChangeItemConnectionNew)changeItem;
			HAPStoryElement sourceEle = (HAPStoryElement)story.getElement(changeConnectionNew.getSourceElementId());
			HAPStoryElement targetEle = (HAPStoryElement)story.getElement(changeConnectionNew.getTargetElementId());
			HAPStoryChangeInfoConnection connectionInfo = changeConnectionNew.getConnectionInfo();
			if(connectionInfo.getConnectionType().equals(HAPConstantShared.STORYCONNECTION_TYPE_CONTAIN)) {
				HAPStoryChangeInfoConnectionContainer containConnectionInfo = (HAPStoryChangeInfoConnectionContainer)connectionInfo;
				HAPPath childPath = sourceEle.addChild(new HAPStoryChildElement(targetEle.getElementId(), containConnectionInfo.getMetaData()), containConnectionInfo.getChildPath());
				if(ifRevertable(saveRevert, changeItem)) {
					List<HAPChangeItem> revertChanges = new ArrayList<HAPChangeItem>();
					HAPStoryChangeItemConnectionDelete deleteChange = new HAPStoryChangeItemConnectionDelete(changeConnectionNew.getSourceElementId(), changeConnectionNew.getTargetElementId(), new HAPStoryChangeInfoConnectionContainer(childPath));
					revertChanges.add(deleteChange);
					changeItem.setRevertChanges(revertChanges);
				}
			}
		}
		else if(changeType.equals(HAPConstantShared.STORYDESIGN_CHANGETYPE_CONNECTION_DELETE)) {
			HAPStoryChangeItemConnectionDelete changeConnectionDelete = (HAPStoryChangeItemConnectionDelete)changeItem;
			HAPStoryElement sourceEle = (HAPStoryElement)story.getElement(changeConnectionDelete.getSourceElementId());
			HAPStoryElement targetEle = (HAPStoryElement)story.getElement(changeConnectionDelete.getTargetElementId());
			HAPStoryChangeInfoConnection connectionInfo = changeConnectionDelete.getConnectionInfo();
			if(connectionInfo.getConnectionType().equals(HAPConstantShared.STORYCONNECTION_TYPE_CONTAIN)) {
				HAPStoryChangeInfoConnectionContainer containConnectionInfo = (HAPStoryChangeInfoConnectionContainer)connectionInfo;
				HAPStoryContainerChildrenElementsWrapper childElementSingle = sourceEle.removeChild(containConnectionInfo.getChildPath());
				if(ifRevertable(saveRevert, changeItem)) {
					List<HAPChangeItem> revertChanges = new ArrayList<HAPChangeItem>();
					HAPStoryChangeItemConnectionNew newChange = new HAPStoryChangeItemConnectionNew(changeConnectionDelete.getSourceElementId(), changeConnectionDelete.getTargetElementId(), new HAPStoryChangeInfoConnectionContainer(containConnectionInfo.getChildPath(), childElementSingle.getChildElement().getMetaData()));
					revertChanges.add(newChange);
					changeItem.setRevertChanges(revertChanges);
				}
			}
		}
		else if(changeType.equals(HAPConstantShared.STORYDESIGN_CHANGETYPE_RUNNABLE_NEW)) {
			HAPStoryStory storyStory = (HAPStoryStory)story;
			HAPStoryChangeItemRunnableNew changeNew = (HAPStoryChangeItemRunnableNew)changeItem;
			HAPStoryRunnable runnable = changeNew.getRunnable();
			HAPStoryAlias alias = changeNew.getAlias();
			runnable = storyStory.addRunnable(runnable, alias);
			changeNew.setRunnable(runnable);
			//revert changes info
			if(ifRevertable(saveRevert, changeItem)) {
				List<HAPChangeItem> revertChanges =new ArrayList<HAPChangeItem>();
				revertChanges.add(new HAPStoryChangeItemRunnableDelete(runnable.getId()));
				changeItem.setRevertChanges(revertChanges);
			}
		}
		else if(changeType.equals(HAPConstantShared.STORYDESIGN_CHANGETYPE_RUNNABLE_DELETE)) {
			HAPStoryStory storyStory = (HAPStoryStory)story;
			HAPStoryChangeItemRunnableDelete changeDelete = (HAPStoryChangeItemRunnableDelete)changeItem;
			HAPStoryAlias alias = storyStory.getRunnableAlias(changeDelete.getRunnableId());
			String runnableId = changeDelete.getRunnableId();
			HAPStoryRunnable runnable = storyStory.deleteRunnable(runnableId);
			//revert changes info
			if(ifRevertable(saveRevert, changeItem)) {
				List<HAPChangeItem> revertChanges = new ArrayList<HAPChangeItem>();
				revertChanges.add(new HAPStoryChangeItemRunnableNew(runnable, alias));
				changeItem.setRevertChanges(revertChanges);
			}
		}
		
		if(extendChanges!=null) {
			changeItem.setExtended();
		}
	}
	
	private boolean ifRevertable(boolean saveRevert, HAPChangeItem changeItem) {
		if(!saveRevert) {
			return false;
		}
		return changeItem.isRevertable();
	}

}
