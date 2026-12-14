package com.nosliw.core.application.common.design;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.nosliw.common.constant.HAPAttribute;
import com.nosliw.common.constant.HAPEntityWithAttribute;
import com.nosliw.common.info.HAPEntityInfoImp;
import com.nosliw.common.serialization.HAPSerializationFormat;
import com.nosliw.common.serialization.HAPUtilityJson;
import com.nosliw.common.utils.HAPConstantShared;
import com.nosliw.core.application.common.brick.HAPIdBrick;
import com.nosliw.core.application.common.brick.HAPIdBrickType;

@HAPEntityWithAttribute
public abstract class HAPDesign extends HAPEntityInfoImp{

	@HAPAttribute
	public static final String IDINDEX = "idIndex";

	@HAPAttribute
	public static final String OWNER = "owner";
	
	@HAPAttribute
	public static final String BUILDERID = "builderId";
	
	@HAPAttribute
	public static final String ROOTBRICKTYPE = "rootBrickType";
	
	@HAPAttribute
	public static final String STORY = "story";
	
	@HAPAttribute
	public static final String INITSTEP = "initStep";
	
	@HAPAttribute
	public static final String STEP = "step";
	
	private HAPManagerChange m_changeMan;

	private int m_index = 0;
	
	private String m_owner;
	
	private String m_builderId;
	
	private HAPIdBrickType m_rootBrickType;
	
	private HAPStory m_story;
	
	private HAPStep m_initStep;
	
	private List<HAPStep> m_changeHistory;
	
	public HAPDesign(HAPManagerChange changeMan) {
		this.m_changeHistory = new ArrayList<HAPStep>();
		this.m_changeMan = changeMan;
	}
	
	public HAPDesign(String id, HAPIdBrickType rootBrickType, String builderId, HAPManagerChange changeMan) {
		this(changeMan);
		this.setId(id);
		this.m_rootBrickType = rootBrickType;
		this.m_builderId = builderId;
	}
	
	abstract public HAPSessionChange newChangeReqestSession(HAPConfigureSessionChange configure);
	
	public HAPIdBrickType getRootBrickType() {    return this.m_rootBrickType;      }
	public void setRootBrickType(HAPIdBrickType brickType) {      this.m_rootBrickType = brickType;       }
	public HAPIdBrick getBrickId() {    return new HAPIdBrick(this.m_rootBrickType, HAPConstantShared.BRICK_DIVISION_STORY, this.getId());      }

	public String getOwner() {      return this.m_owner;      }
	public void setOwner(String owner) {      this.m_owner = owner;      }
	
	public String getBuilderId() {  return this.m_builderId;     }
	public void setBuilderId(String builderId) {     this.m_builderId = builderId;     }
	
	public HAPStory getStory() {    return this.m_story;     }
	public void setStory(HAPStory story) {      this.m_story = story;      }

	public void addStep(HAPStep step) {    this.m_changeHistory.add(step);     }
	
	public void newInitStep() {		this.m_initStep = new HAPStep(HAPConstantShared.STORYDESIGN_STEP_TYPE_INIT, new HAPStoryDesignMetadataStepInit());}
	public void setInitStep(HAPStep step) {     this.m_initStep = step;       }
	
	public void newStep(HAPMetadataStep metaData) {
		HAPStep step = new HAPStep(HAPConstantShared.STORYDESIGN_STEP_TYPE_WIZZARD, metaData);
		this.addStep(step);
	}
	
	public void newEndStep(HAPMetadataStep metaData) {
		HAPStep step = new HAPStep(HAPConstantShared.STORYDESIGN_STEP_TYPE_END, metaData);
		this.addStep(step);
	}

	public HAPSessionChange newChangeReqestSession() {     return this.newChangeReqestSession(null);	}
	
	protected List<HAPChangeItem> applyChanges(List<HAPChangeItem> changesRequest, HAPConfigureSessionChange configure){
		List<HAPChangeItem> changes = new ArrayList<HAPChangeItem>();
		if(configure.isExtend()) {
			this.m_changeMan.applyChanges(this.m_story, changesRequest, changes);
		}
		else {
			this.m_changeMan.applyChanges(this.m_story, changesRequest);
			changes.addAll(changesRequest);
		}

		HAPStep step = this.getCurrentStep();
		step.addChanges(changesRequest, changes);
		return changes;
	}
	
	public void removeStep() {
		this.rollBackStep();
		this.m_changeHistory.remove(this.m_changeHistory.size()-1);
	}

	public void rollBackStep() {
		HAPStep step = this.getCurrentStep();
		this.m_changeMan.revertChange(m_story, step.getChanges());
		step.clear();
	}
	
	public List<HAPMetadataStep> getStepInfos(){
		List<HAPMetadataStep> out = new ArrayList<HAPMetadataStep>();
		for(int i=0; i<this.m_changeHistory.size(); i++) {
			out.add(m_changeHistory.get(i).getMetaData());
		}
		return out;      
	}
	
	public int getCurrentStepIndex() {    return this.m_changeHistory.size()-1;      }
	
	public HAPStep getCurrentStep() {
		if(this.m_changeHistory.size()==0) {
			return this.m_initStep;
		}
		else {
			return this.m_changeHistory.get(this.m_changeHistory.size()-1);    
		}
	}
	public boolean isFirstStep() {    return this.getCurrentStepIndex()==0;      }
	
	public String generateId() {    
		this.m_index++;
		return this.m_index+"";
	}
	
	@Override
	protected void buildJsonMap(Map<String, String> jsonMap, Map<String, Class<?>> typeJsonMap){
		super.buildJsonMap(jsonMap, typeJsonMap);
		jsonMap.put(ROOTBRICKTYPE, this.m_rootBrickType.toStringValue(HAPSerializationFormat.JSON));
		jsonMap.put(OWNER, this.m_owner);
		jsonMap.put(BUILDERID, this.m_builderId);
		jsonMap.put(STORY, this.m_story.toStringValue(HAPSerializationFormat.JSON));
		jsonMap.put(INITSTEP, this.m_initStep.toStringValue(HAPSerializationFormat.JSON));
		jsonMap.put(STEP, HAPUtilityJson.buildJson(this.m_changeHistory, HAPSerializationFormat.JSON));
	}
		
	
}
