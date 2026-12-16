package com.nosliw.core.tool.brush.api;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.nosliw.common.constant.HAPEntityWithAttribute;
import com.nosliw.common.exception.HAPServiceData;
import com.nosliw.common.serialization.HAPSerializationFormat;
import com.nosliw.common.serialization.HAPServiceParseEntity;
import com.nosliw.common.serialization.HAPUtilityJson;
import com.nosliw.common.utils.HAPConstantShared;
import com.nosliw.core.application.common.brick.HAPIdBrick;
import com.nosliw.core.application.common.brick.HAPIdBrickType;
import com.nosliw.core.application.common.datasource.HAPQueryServiceDefinition;
import com.nosliw.core.application.common.datasource.HAPServiceProfile;
import com.nosliw.core.application.common.design.HAPMetadataStep;
import com.nosliw.core.application.common.standalone.HAPStandaloneProviderRequest;
import com.nosliw.core.application.common.standalone.HAPStandaloneResponse;
import com.nosliw.core.application.entity.datasource.HAPServiceDataSource;
import com.nosliw.core.configure.global.HAPConfigureGlobalApplication;
import com.nosliw.core.runtime.HAPRuntimeManager;
import com.nosliw.tool.brush.design.HAPBrushDesign;
import com.nosliw.tool.brush.design.HAPStoryBuilderRequest;
import com.nosliw.tool.brush.design.HAPStoryBuilderResponse;
import com.nosliw.tool.brush.design.HAPStoryManagerDesign;
import com.nosliw.tool.brush.design.standalone.HAPStoryManagerStandalone;
import com.nosliw.tool.brush.service.HAPConfigureStoryDataSource;
import com.nosliw.tool.brush.service.HAPStoryService;

@RestController
@RequestMapping("/nosliw/brush")
@HAPEntityWithAttribute
public class HAPAPIBrush {

	@Autowired
	private HAPStoryService m_storyService;
	
	@Autowired
	private HAPStoryManagerDesign m_designManager;
	
	@Autowired
	private HAPServiceParseEntity m_entityParseService;
	
	@Autowired
	private HAPStoryManagerStandalone m_standaloneMan;
	
	@Autowired
	private HAPConfigureGlobalApplication m_globalAppConfigure;
	
	@Autowired
	private HAPConfigureStoryDataSource m_dataSourceConfigure;
	
	@Autowired
	private HAPServiceDataSource m_dataSourceService;
	
	private final static Logger LOGGER = Logger.getLogger(HAPAPIBrush.class.getName());
	
	private void logEndpoint(String endpoint, String details) {
		LOGGER.info(endpoint + " :: " + details);
	}
	
	private void logEndpointResult(String endpoint, String details, Object result) {
		LOGGER.info(endpoint + " :: " + details + " -> " + String.valueOf(result));
	}

	@PostMapping("/design/new")
    public String newDesign(@RequestParam String builderId, @RequestParam String brickType, @RequestParam String brickVersion) {
		logEndpoint("/design/new", "builderId=" + builderId + ", brickType=" + brickType + ", brickVersion=" + brickVersion);
		HAPBrushDesign storyDesign = m_designManager.newStoryDesign(new HAPIdBrickType(brickType, brickVersion), builderId, null);
		HAPStoryBuilderResponse newResponse = this.createResponseBuild(storyDesign);
		HAPServiceData out = HAPServiceData.createSuccessData(newResponse);
		logEndpointResult("/design/new", "Success", out);
	    return HAPUtilityJson.formatJson(out.toStringValue(HAPSerializationFormat.JSON_FULL));
	}	

	@PostMapping("/design/build")
    public String buildDesignNext(@RequestBody String requestBody) {
		logEndpoint("/design/build", "requestBody=" + requestBody);
		HAPStoryBuilderRequest request = (HAPStoryBuilderRequest)this.m_entityParseService.parseEntityJSONExplicit(new JSONObject(requestBody), HAPStoryBuilderRequest.ENTITYNAMEFORSERIALIZE);
		HAPBrushDesign storyDesign = m_designManager.designStory(request);
		HAPStoryBuilderResponse buildResponse = this.createResponseBuild(storyDesign);
		HAPServiceData out = HAPServiceData.createSuccessData(buildResponse);
		logEndpointResult("/design/build", "Success", out);
		return HAPUtilityJson.formatJson(out.toStringValue(HAPSerializationFormat.JSON_FULL));
	}	

	@GetMapping("/design/build/{brickType}/{brickVersion}/{id}")
    public String getDesignBuild(@PathVariable String brickType, @PathVariable String brickVersion, @PathVariable String id) {
		logEndpoint("/design/build/{brickType}/{brickVersion}/{id}", "brickType=" + brickType + ", brickVersion=" + brickVersion + ", id=" + id);
		HAPBrushDesign storyDesign = m_designManager.getDesign(buildBrickId(brickType, brickVersion, id));
		HAPStoryBuilderResponse buildResponse = null;
		if(storyDesign!=null) {
			buildResponse = this.createResponseBuild(storyDesign);
		}
		HAPServiceData out = HAPServiceData.createSuccessData(buildResponse);
		logEndpointResult("/bundle/{brickType}/{brickVersion}/{id}", "Success", out);
		return HAPUtilityJson.formatJson(out.toStringValue(HAPSerializationFormat.JSON_FULL));
	}	
	
	@PostMapping("/design/datasource")
    public String queryDataSource() {
		logEndpoint("/design/datasource", "querying data source");
		Map<String, Object> parmsValue = new LinkedHashMap<String, Object>();
		HAPQueryServiceDefinition query = new HAPQueryServiceDefinition();
		
		List<String> tags = m_dataSourceConfigure.getTag();
		if(tags!=null) {
			for(String tag : tags) {
				query.addKeywords(tag);
			}
		}
		
		List<HAPServiceProfile> serviceDefs = this.m_dataSourceService.queryDefinition(query);
		HAPServiceData out = HAPServiceData.createSuccessData(serviceDefs);
        logEndpointResult("/design/datasource", "Success", out);
        return out.toStringValue(HAPSerializationFormat.JSON);
		
//		parmsValue.put(HAPGatewayService.COMMAND_SEARCHDEFINITION_QUERY, query);
//		HAPServiceData out = HAPUtilityGateway.executeGatewaySingle(m_globalAppConfigure.getCoreBaseurl(), HAPConstantShared.GATEWAY_SERVICE, HAPGatewayService.COMMAND_SEARCHDEFINITION, parmsValue, this.m_resteTemplate);
//		logEndpointResult("/design/datasource", "Success", out);
//	    return HAPUtilityJson.formatJson(out.toStringValue(HAPSerializationFormat.JSON_FULL));
	}	

	@GetMapping("/design/{brickType}/{brickVersion}/{id}")
    public String getDesign(@PathVariable String brickType, @PathVariable String brickVersion, @PathVariable String id) {
		logEndpoint("/design/{brickType}/{brickVersion}/{id}", "brickType=" + brickType + ", brickVersion=" + brickVersion + ", id=" + id);
		HAPBrushDesign design = m_designManager.getDesign(buildBrickId(brickType, brickVersion, id));
		HAPServiceData out = HAPServiceData.createSuccessData(design);
		logEndpointResult("/design/{brickType}/{brickVersion}/{id}", "Success", out);
	    return HAPUtilityJson.formatJson(out.toStringValue(HAPSerializationFormat.JSON_FULL));
	}	

	@PostMapping("/bundle/convert/{brickType}/{brickVersion}/{id}")
    public String convertDesignToManual(@PathVariable String brickType, @PathVariable String brickVersion, @PathVariable String id) {
		logEndpoint("/bundle/convert/{brickType}/{brickVersion}/{id}", "brickType=" + brickType + ", brickVersion=" + brickVersion + ", id=" + id);
		this.m_storyService.convertDesignToManual(buildBrickId(brickType, brickVersion, id), HAPRuntimeManager.RUNTIME_JS_BROWSER);
		HAPServiceData out = HAPServiceData.createSuccessData();
		logEndpointResult("/bundle/convert/{brickType}/{brickVersion}/{id}", "Success", out);
	    return HAPUtilityJson.formatJson(out.toStringValue(HAPSerializationFormat.JSON_FULL));
	}	

	@PostMapping("/bundle/{brickType}/{brickVersion}/{id}")
    public String compileToBundle(@PathVariable String brickType, @PathVariable String brickVersion, @PathVariable String id) {
		logEndpoint("/bundle/{brickType}/{brickVersion}/{id}", "brickType=" + brickType + ", brickVersion=" + brickVersion + ", id=" + id);
		JSONObject bundle =  this.m_storyService.compileToBundle(buildBrickId(brickType, brickVersion, id), HAPRuntimeManager.RUNTIME_JS_BROWSER);
		HAPServiceData out = HAPServiceData.createSuccessData(bundle);
		logEndpointResult("/bundle/{brickType}/{brickVersion}/{id}", "Success", out);
	    return HAPUtilityJson.formatJson(out.toStringValue(HAPSerializationFormat.JSON_FULL));
	}	

	@GetMapping("/bundle/{brickType}/{brickVersion}/{id}")
    public String getBundle(@PathVariable String brickType, @PathVariable String brickVersion, @PathVariable String id) {
		logEndpoint("/bundle/{brickType}/{brickVersion}/{id}", "brickType=" + brickType + ", brickVersion=" + brickVersion + ", id=" + id);
		JSONObject bundle = this.m_storyService.getBundle(buildBrickId(brickType, brickVersion, id), HAPRuntimeManager.RUNTIME_JS_BROWSER);
		HAPServiceData out = HAPServiceData.createSuccessData(bundle);
		logEndpointResult("/bundle/{brickType}/{brickVersion}/{id}", "Success", out);
	    return HAPUtilityJson.formatJson(out.toStringValue(HAPSerializationFormat.JSON_FULL));
	}	

	@PostMapping("/standalone")
    public String buildStandAlone(@RequestBody String requestBody) {
		logEndpoint("/standalone", "requestBody=" + requestBody);
		List<HAPStandaloneResponse> out = new ArrayList<HAPStandaloneResponse>();
		JSONArray requestJsonArray = new JSONArray(requestBody);
		for(int i=0; i<requestJsonArray.length(); i++) {
			HAPStandaloneProviderRequest request = new HAPStandaloneProviderRequest();
			request.buildObject(requestJsonArray.getJSONObject(i), HAPSerializationFormat.JSON);
			
			out.add(this.m_standaloneMan.buildStandalone((JSONObject)request.getParms()));
		}
		HAPServiceData serviceData = HAPServiceData.createSuccessData(out);
		logEndpointResult("/standalone", "Success", serviceData);
	    return HAPUtilityJson.formatJson(serviceData.toStringValue(HAPSerializationFormat.JSON_FULL));
	}	
	
	private HAPStoryBuilderResponse createResponseBuild(HAPBrushDesign storyDesign) {
		HAPStoryBuilderResponse out = new HAPStoryBuilderResponse(storyDesign.getBrickId());
	    for(HAPMetadataStep stepInfo : this.m_designManager.buildStepsInfo(storyDesign)) {
	    	out.addStepInfo(stepInfo);
	    }
		out.setCurrentSetp(storyDesign.getCurrentStepIndex());
		return out;
	}

	private HAPIdBrick buildBrickId(String brickType, String brickVersion, String brickId) {
		return new HAPIdBrick(new HAPIdBrickType(brickType, brickVersion), HAPConstantShared.BRICK_DIVISION_STORY, brickId);
	}
}