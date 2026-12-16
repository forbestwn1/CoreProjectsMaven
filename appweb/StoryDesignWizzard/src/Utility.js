
import { newDesignService, nextStepDesignService } from './Service'
import { designReducer, initialState, newDesign, updateDesignGlobal, nextStep, lastStep } from './reducers/designReducer';
import { setGlobalLoading } from './globalLoading'
import { setGlobalError } from './globalError'


export const commonUtility = function () {

    var loc_out = {

        buildDesignIdKey : function(designId){
            if(designId!=undefined){
              const parts = [designId.division, designId.brickTypeId.brickType, designId.brickTypeId.version, designId.id];
              return parts.join("_");
            }
        },

        parsDesignIdKey : function(designKey){
            const parts = designKey.split("_");
            return {
                division : parts[0],
                brickTypeId : {
                    brickType : parts[1],
                    version : parts[2]
                },
                id : parts[3]
            };
        }
    };

    return loc_out;

}();

export const naviationUtility = function () {

    var loc_out = {

        isFinishStep: function (designState) {
            const designSteps = designState.steps;
            if (!designSteps || designSteps.length === 0) return false;
            const currentStep = designSteps[designState.currentStepUI];
            return stateUtility.isFinishStep(currentStep);
        },

        back: function (designState, designDispatch) {
            if (designState.currentStepUI != 0) {
                designDispatch(lastStep());
            }
        },

        next: function (designState, designDispatch) {
        	var node_COMMONATRIBUTECONSTANT = nosliw.getNodeData("constant.COMMONATRIBUTECONSTANT");
        
            setGlobalLoading(true);
            const designSteps = designState.steps;
            const currentStep = designSteps ? designSteps[designState.currentStepUI] : undefined;
            if (designState.currentStepUI < designState.currentStepServer && designState.isStepDirty[designState.currentStepUI] == false) {
                designDispatch(nextStep());
            }
            else {
                nextStepDesignService(designState.designId, currentStep)
                    .then((response) => {
                        // Handle response
                        var buildResponse = response.data.data;
                        var steps = buildResponse[node_COMMONATRIBUTECONSTANT.STORYBUILDERRESPONSE_STEPINFO];
                        var currentStepIndex = buildResponse[node_COMMONATRIBUTECONSTANT.STORYBUILDERRESPONSE_CURRENTSTEP];
                        designDispatch(updateDesignGlobal(designState.designId, steps, currentStepIndex));
                    })
                    .catch((error) => {
                        console.error(JSON.stringify(error));
                        setGlobalError('Error, please try again later');
                    });            }
            setGlobalLoading(false);
        }

    };

    return loc_out;

}();

export const stateUtility = function () {


    var loc_out = {

        isFinishStep: function (step) {
            var node_COMMONATRIBUTECONSTANT = nosliw.getNodeData("constant.COMMONATRIBUTECONSTANT");
            var node_COMMONCONSTANT = nosliw.getNodeData("constant.COMMONCONSTANT");
            return step[node_COMMONATRIBUTECONSTANT.METADATASTEP_TYPE] == node_COMMONCONSTANT.STORYDESIGN_STEP_METADATATYPE_END;
        },

        getStepDisplayInfo : function(step){
            if(this.isFinishStep(step)){
                return {
                    "name" : "Complete",
                    "description" : "Complete"
                };
            }
            else{
                return {
                    name : step.stepDefinition.name,
                    description : step.stepDefinition.description
                }
            }

        },

        getCurrentStepDisplayInfo: function (designState) {
            if (designState.steps.length != 0) {
                return this.getStepDisplayInfo(designState.steps[designState.currentStepUI]);
            }
        },

        buildCleanStepDirty: function (steps) {
            let isStepDirty = [];
            for (let step in steps) {
                isStepDirty.push(false);
            }
            return isStepDirty;
        },


    };
    return loc_out;

}();

export const questionairUtility = function () {

    var loc_getAllItemsInGroup = function (questionair) {
        var node_COMMONATRIBUTECONSTANT = nosliw.getNodeData("constant.COMMONATRIBUTECONSTANT");
        var node_COMMONCONSTANT = nosliw.getNodeData("constant.COMMONCONSTANT");
        return questionair[node_COMMONATRIBUTECONSTANT.STORYWIZZARDQUESTIONAIR_ITEM];
    };

    var loc_getDecendentQuestionairByTag = function (questionair, tag) {
        var node_COMMONATRIBUTECONSTANT = nosliw.getNodeData("constant.COMMONATRIBUTECONSTANT");
        var node_COMMONCONSTANT = nosliw.getNodeData("constant.COMMONCONSTANT");

        if (questionair[node_COMMONATRIBUTECONSTANT.STORYWIZZARDQUESTIONAIR_TAG] === tag) {
            return questionair;
        }

        var questionairType = questionair[node_COMMONATRIBUTECONSTANT.STORYWIZZARDQUESTIONAIR_TYPE];
        if (questionairType == node_COMMONCONSTANT.STORYDESIGN_QUESTIONTYPE_GROUP) {
            var children = loc_getAllItemsInGroup(questionair);
            for (let i in children) {
                var child = children[i];
                var result = loc_getDecendentQuestionairByTag(child, tag);
                if (result) return result;
            }
        }
    };

    var loc_getChildQuestionairByValueType = function (questionair, valueType) {
        var node_COMMONATRIBUTECONSTANT = nosliw.getNodeData("constant.COMMONATRIBUTECONSTANT");
        var node_COMMONCONSTANT = nosliw.getNodeData("constant.COMMONCONSTANT");

        var items = loc_getAllItemsInGroup(questionair);

        for (var i = 0; i < items.length; i++) {
            var item = items[i];
            var questionairType = item[node_COMMONATRIBUTECONSTANT.STORYWIZZARDQUESTIONAIR_TYPE];
            if (questionairType == node_COMMONCONSTANT.STORYDESIGN_QUESTIONTYPE_GROUP) {
                var out = loc_getChildQuestionairByValueType(item, valueType);
                if (out) return out;
            }
            else {
                if (items[i][node_COMMONATRIBUTECONSTANT.STORYWIZZARDQUESTIONAIR_VALUETYPE] === valueType) {
                    return items[i];
                }
            }

        }
        return null;
    };

    var loc_getChildQuestionairByTag = function (questionair, tag) {
        var node_COMMONATRIBUTECONSTANT = nosliw.getNodeData("constant.COMMONATRIBUTECONSTANT");
        var node_COMMONCONSTANT = nosliw.getNodeData("constant.COMMONCONSTANT");

        var items = loc_getAllItemsInGroup(questionair);

        for (var i = 0; i < items.length; i++) {
            var item = items[i];
            if (items[i][node_COMMONATRIBUTECONSTANT.STORYWIZZARDQUESTIONAIR_TAG] === tag) {
                return items[i];
            }
        }
        return null;
    };


    var loc_out = {

        getErrorMessageFromQuesionair: function (questionair) {
            var node_COMMONATRIBUTECONSTANT = nosliw.getNodeData("constant.COMMONATRIBUTECONSTANT");
            var node_COMMONCONSTANT = nosliw.getNodeData("constant.COMMONCONSTANT");
            let error = questionair[node_COMMONATRIBUTECONSTANT.STORYWIZZARDQUESTIONAIRITEMDYNAMIC_ERROR];
            if (error != undefined) {
                return error[node_COMMONATRIBUTECONSTANT.STORYWIZZARDERRORINQUESTIONAIR_MESSAGE];
            }
        },

        clearError: function (questionair) {
            var node_COMMONATRIBUTECONSTANT = nosliw.getNodeData("constant.COMMONATRIBUTECONSTANT");
            var node_COMMONCONSTANT = nosliw.getNodeData("constant.COMMONCONSTANT");

            var questionairType = questionair[node_COMMONATRIBUTECONSTANT.STORYWIZZARDQUESTIONAIR_TYPE];
            if (questionairType == node_COMMONCONSTANT.STORYDESIGN_QUESTIONTYPE_ITEM_DYNAMIC) {
                questionair[node_COMMONATRIBUTECONSTANT.STORYWIZZARDQUESTIONAIRITEMDYNAMIC_ERROR] = undefined;
            }
            else if (questionairType == node_COMMONCONSTANT.STORYDESIGN_QUESTIONTYPE_GROUP) {
                for (let child in questionair[node_COMMONATRIBUTECONSTANT.STORYWIZZARDQUESTIONAIR_ITEM]) {
                    this.clearError(child);
                }
            }

        },

        getAllItemsInGroup: function (questionair) {
            return loc_getAllItemsInGroup(questionair);
        },

        getChildQuestionairByTag: function (questionair, tag) {
            return loc_getChildQuestionairByTag(questionair, tag);
        },

        getChildQuestionairByValueType: function (questionair, valueType) {
            return loc_getChildQuestionairByValueType(questionair, valueType);
        },

        getDecendentQuestionairByTag: function (questionair, tag) {
            return loc_getDecendentQuestionairByTag(questionair, tag);
        },

        getValueFromQuestionairItem: function (questionair) {
            var node_COMMONATRIBUTECONSTANT = nosliw.getNodeData("constant.COMMONATRIBUTECONSTANT");
            var node_COMMONCONSTANT = nosliw.getNodeData("constant.COMMONCONSTANT");

            var questionairType = questionair[node_COMMONATRIBUTECONSTANT.STORYWIZZARDQUESTIONAIR_TYPE];
            if (questionairType == node_COMMONCONSTANT.STORYDESIGN_QUESTIONTYPE_ITEM_DYNAMIC) {
                if (questionair[node_COMMONATRIBUTECONSTANT.STORYWIZZARDQUESTIONAIRITEMDYNAMIC_ISDIRTY] == true) {
                    return questionair[node_COMMONATRIBUTECONSTANT.STORYWIZZARDQUESTIONAIRITEMDYNAMIC_CHANGEDVALUE];
                }
                else {
                    return questionair[node_COMMONATRIBUTECONSTANT.STORYWIZZARDQUESTIONAIRITEMDYNAMIC_DEFAULTVALUE];
                }
            }
            else if (questionairType == node_COMMONCONSTANT.STORYDESIGN_QUESTIONTYPE_ITEM_STATIC) {
                return questionair[node_COMMONATRIBUTECONSTANT.STORYWIZZARDQUESTIONAIRITEMSTATIC_VALUE];
            }
        }

    };

    return loc_out;

}();
