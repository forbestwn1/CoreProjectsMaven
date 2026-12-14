package com.nosliw.tool.brush.design;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.nosliw.common.serialization.HAPServiceParseEntity;
import com.nosliw.common.utils.HAPUtilityFileNio;
import com.nosliw.core.application.common.brick.HAPIdBrick;
import com.nosliw.core.application.common.brick.HAPIdBrickType;
import com.nosliw.core.application.common.design.HAPMetadataStep;
import com.nosliw.core.service.idgenerator.HAPServiceIdGenerator;
import com.nosliw.tool.brush.design.change.HAPStoryManagerChange;
import com.nosliw.tool.brush.service.HAPConfigureStoryPersistence;

@Component
public class HAPStoryManagerDesign {

	@Autowired
	private HAPServiceIdGenerator m_idGenerator;
	
	@Autowired
	private HAPStoryManagerChange m_changeMan;
	
	@Autowired
	private HAPServiceParseEntity m_entityParseService;
	
	@Autowired
	private HAPConfigureStoryPersistence m_storyConfigure;
	
    private Map<String, HAPStoryBuilder> m_builders;	
	
    private Map<String, Map<String, HAPBrushDesign>> m_designs;
    
    public HAPStoryManagerDesign() {
    	this.m_builders = new LinkedHashMap<String, HAPStoryBuilder>();
    	this.m_designs = new LinkedHashMap<String, Map<String, HAPBrushDesign>>();
    }
    
	@Autowired
	void setBuilders(List<HAPStoryBuilder> builders) {
		for(HAPStoryBuilder builder : builders) {
			this.m_builders.put(builder.getBuilderId(), builder);
		}
	}
	
	public HAPBrushDesign getDesign(HAPIdBrick brickId) {   
		HAPBrushDesign out = null;
		Map<String, HAPBrushDesign> byIds = this.m_designs.get(brickId.getBrickTypeId().getKey());
		if(byIds!=null) {
			out = byIds.get(brickId.getId());      
		}
		if(out==null) {
			out = HAPStoryDesignUtilityExport.loadDesign(this.getStoryStorageRootPath(), brickId, this.m_entityParseService, this.m_changeMan);
			if(out!=null) {
				this.setDesign(out);
			}
		}
		return out;
	}
	
	public HAPBrushDesign newStoryDesign(HAPIdBrickType brickTypeId, String builderId, String designId) {
		HAPStoryBuilder storyBuilder = this.getBuilder(builderId);
		HAPBrushDesign design = new HAPBrushDesign(designId!=null?designId:this.generateId(), brickTypeId, builderId, this.m_changeMan);
		design = storyBuilder.initDesign(design);
	
		this.setDesign(design);
		
		HAPStoryDesignUtilityExport.saveStoryDesign(design, this.getStoryStorageRootPath());
		return design;
	}
	
	public HAPBrushDesign designStory(HAPStoryBuilderRequest designRequest) {
		HAPBrushDesign design = this.getDesign(designRequest.getBrickId());
		HAPStoryBuilder builder = this.getBuilder(design.getBuilderId());
		design = builder.buildStory(design, designRequest);
		
		this.setDesign(design);

		HAPStoryDesignUtilityExport.saveStoryDesign(design, this.getStoryStorageRootPath());
		return design;
	}

	public List<HAPMetadataStep> buildStepsInfo(HAPBrushDesign storyDesign){
		return this.getBuilder(storyDesign.getBuilderId()).buildStepsInfo(storyDesign);
	}
	
	public Path getStoryStorageRootPath() {
		return HAPUtilityFileNio.buildPath(this.m_storyConfigure.getPath());
	}
	
	private void setDesign(HAPBrushDesign design) {
		String brickTypeKey = design.getRootBrickType().getKey();
		Map<String, HAPBrushDesign> byIds = this.m_designs.get(brickTypeKey);
		if(byIds == null) {
			byIds = new LinkedHashMap<String, HAPBrushDesign>();
			this.m_designs.put(brickTypeKey, byIds);
		}
		byIds.put(design.getId(), design);
	}
	
	private HAPStoryBuilder getBuilder(String builderId) {	return this.m_builders.get(builderId);	}
	
	private String generateId() {		
		return System.currentTimeMillis()+"";
//		return this.m_idGenerator.generateIdStr();	
	}
	
}
