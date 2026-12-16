
import axios from "axios";

export const nextStepDesignService = function(designId, step){
    const payload = {
        brickId: designId,
		command : "next",
		requestData: {
			"step" : step
		}
	};
	const url = getStoryBaseUrl() + "design/build";
	return axios.post(url, payload, {});
};

export const newDesignService = function(payload = {}, config = {}){
	const url = getStoryBaseUrl() + "design/new?builderId=dataSourceDrive&brickType=module&brickVersion=1.0.0";
	return axios.post(url, payload, config);
};

export const getDesignService = function(designId){
	const url = getStoryBaseUrl() + "design/build/" + designId.brickTypeId.brickType + "/" + designId.brickTypeId.version + "/" + designId.id;
	return axios.get(url);
};

export const getDataSourcesService = function(payload = {}, config = {}){
	const url = getStoryBaseUrl() + "design/datasource";
	return axios.post(url, payload, config);
};


const getStoryBaseUrl = function(){
	return nosliw.getConfigureValue("brushUrl");
}

/**
 * 
 */
export const createComponentQuestionItemService = function(){

	var node_COMMONATRIBUTECONSTANT = nosliw.getNodeData("constant.COMMONATRIBUTECONSTANT");
	var node_COMMONCONSTANT = nosliw.getNodeData("constant.COMMONCONSTANT");
	var node_CONSTANT = nosliw.getNodeData("constant.CONSTANT");
	var node_createServiceRequestInfoSequence = nosliw.getNodeData("request.request.createServiceRequestInfoSequence");
    var node_requestServiceProcessor = nosliw.getNodeData("request.requestServiceProcessor");

	var loc_loadServices = function(handler, errorHandler, exceptionHandler){
		var request = node_createServiceRequestInfoSequence({}, {
			success : function(request, serviceDefs){
				var services = [];
				_.each(serviceDefs, function(serviceDef, i){
					var displayResource = serviceDef[node_COMMONATRIBUTECONSTANT.INFOSERVICEINTERFACE_DISPLAY];
					var displayName = displayResource!=undefined?displayResource[node_COMMONATRIBUTECONSTANT.ENTITYINFO_DISPLAYNAME]:undefined;
					if(displayName==undefined)  displayName = serviceDef[node_COMMONATRIBUTECONSTANT.ENTITYINFO_DISPLAYNAME];   
					var service = {
						id : serviceDef[node_COMMONATRIBUTECONSTANT.ENTITYINFO_ID], 
						name : serviceDef[node_COMMONATRIBUTECONSTANT.ENTITYINFO_NAME], 
						displayName : displayName, 
						description : serviceDef[node_COMMONATRIBUTECONSTANT.ENTITYINFO_DESCRIPTION], 
						sinterface :  serviceDef[node_COMMONATRIBUTECONSTANT.SERVICEPROFILE_INTERFACE],
					};
					services.push(service);
				});
				handler(services);
				return services;
			},
			error : function(request, error){
				if(errorHandler!=undefined){
					errorHandler(error);
				}
			},
			exception : function(request, exception){
				if(exceptionHandler!=undefined){
					exceptionHandler(exception);
				}
			}
		});

		var gatewayId = node_COMMONCONSTANT.GATEWAY_SERVICE;
		var command = node_COMMONATRIBUTECONSTANT.GATEWAYSERVICE_COMMAND_SEARCHDEFINITION;
		var parms = {};
		var query = {};
		// query[node_COMMONATRIBUTECONSTANT.QUERYSERVICEDEFINITION_KEYWORDS] = ['demo'];
		parms[node_COMMONATRIBUTECONSTANT.GATEWAYSERVICE_COMMAND_SEARCHDEFINITION_QUERY] = query;
		var gatewayRequest = nosliw.runtime.getGatewayService().getExecuteGatewayCommandRequest(gatewayId, command, parms);
		request.addRequest(gatewayRequest);
		
		node_requestServiceProcessor.processRequest(request);
	};
	
	return {
		getLoadServicesRequest : function(handler, errorHandler, exceptionHandler){
			loc_loadServices(handler, errorHandler, exceptionHandler);
		}
	};
};	

