package com.nosliw.tool.brush.design.change;

import com.nosliw.common.info.HAPEntityInfo;
import com.nosliw.common.path.HAPPath;
import com.nosliw.common.utils.HAPConstantShared;
import com.nosliw.core.application.common.databuild.HAPDataBuild;
import com.nosliw.core.application.common.databuild.HAPDataBuildUtility;
import com.nosliw.core.application.common.datadefinition.HAPDataDefinition;
import com.nosliw.core.application.common.datadefinition.HAPDataDefinitionWritable;
import com.nosliw.core.application.common.datadefinition.HAPDefinitionParmRequest;
import com.nosliw.core.application.common.datadefinition.HAPDefinitionParmResponse;
import com.nosliw.core.application.common.design.HAPSessionChange;
import com.nosliw.core.application.common.design.HAPStoryReferenceElement;
import com.nosliw.core.application.common.interactive.HAPInteractiveResultTask;
import com.nosliw.core.application.common.interactive.HAPInteractiveTask;
import com.nosliw.tool.brush.definition.HAPStoryElementEndPointIO;
import com.nosliw.tool.brush.definition.HAPStoryElementWithConstant;
import com.nosliw.tool.brush.definition.HAPStoryElementWithDataExpression;
import com.nosliw.tool.brush.definition.HAPStoryElementWithEndPoint;
import com.nosliw.tool.brush.definition.HAPStoryElementWithVariable;
import com.nosliw.tool.brush.definition.element.HAPStoryElementAccessoryCommand;
import com.nosliw.tool.brush.definition.element.HAPStoryElementAccessoryConstant;
import com.nosliw.tool.brush.definition.element.HAPStoryElementAccessoryDataExpression;
import com.nosliw.tool.brush.definition.element.HAPStoryElementAccessoryVariable;
import com.nosliw.tool.brush.definition.element.HAPStoryElementEndPointIOConstant;
import com.nosliw.tool.brush.definition.element.HAPStoryElementEndPointIODataExpression;
import com.nosliw.tool.brush.definition.element.HAPStoryElementEndPointIOVariable;
import com.nosliw.tool.brush.design.HAPStorySessionChange;

public class HAPStoryChangeUtility {

	public static HAPStoryChangeItemElementNew buildNewAppendConstantChange(HAPSessionChange changeSession1, HAPStoryReferenceElement parentRef, HAPDataBuild dataBuild, HAPEntityInfo entityInfo) {
		HAPStorySessionChange changeSession = (HAPStorySessionChange)changeSession1;
		
		String dataBuildType = dataBuild.getExpressionChosen();
		if(HAPConstantShared.DATABUILD_CHOSEN_CONSTANT.equals(dataBuildType)) {
			//variable element
			HAPStoryElementAccessoryConstant constantEle = new HAPStoryElementAccessoryConstant(entityInfo);
			HAPStoryChangeItemElementNew newConstantChange = changeSession.addChangeItemNew(constantEle);
			changeSession.addChangeConnectionNew(parentRef, newConstantChange.getElementId(), new HAPStoryChangeInfoConnectionContainer(HAPStoryElementWithConstant.getAddConstantChildPath(entityInfo.getName())));

			//end point element
			HAPStoryElementEndPointIO endPointEle = new HAPStoryElementEndPointIOConstant(HAPDataBuildUtility.getData(dataBuild));
			HAPStoryChangeItemElementNew newEndpointChange = changeSession.addChangeItemNew(endPointEle);
			changeSession.addChangeConnectionNew(newConstantChange.getElementId(), newEndpointChange.getElementId(), new HAPStoryChangeInfoConnectionContainer(new HAPPath(HAPStoryElementWithEndPoint.CHILD_ENDPOINT)));
			return newConstantChange;
		}
		else if(HAPConstantShared.DATABUILD_CHOSEN_EXPRESSION.equals(dataBuildType)){
			HAPStoryElementAccessoryDataExpression dataExpressionEle = new HAPStoryElementAccessoryDataExpression(entityInfo);
			HAPStoryChangeItemElementNew newDataExpressionChange = changeSession.addChangeItemNew(dataExpressionEle);
			changeSession.addChangeConnectionNew(parentRef, newDataExpressionChange.getElementId(), new HAPStoryChangeInfoConnectionContainer(HAPStoryElementWithDataExpression.getAddDataExpressionChildPath(entityInfo.getName())));

			//end point element
			HAPStoryElementEndPointIODataExpression endPointEle = new HAPStoryElementEndPointIODataExpression();
			endPointEle.setValueObj(HAPDataBuildUtility.getExpressionObj(dataBuild));
			HAPStoryChangeItemElementNew newEndpointChange = changeSession.addChangeItemNew(endPointEle);
			changeSession.addChangeConnectionNew(newDataExpressionChange.getElementId(), newEndpointChange.getElementId(), new HAPStoryChangeInfoConnectionContainer(new HAPPath(HAPStoryElementWithEndPoint.CHILD_ENDPOINT)));
			return newDataExpressionChange;
		}
		
		return null;
		
	}
	
	public static HAPStoryChangeItemElementNew buildNewAppendVariableChange(HAPSessionChange changeSession1, HAPStoryReferenceElement parentRef, HAPDataDefinitionWritable dataDefinition, HAPEntityInfo variableInfo) {
		HAPStorySessionChange changeSession = (HAPStorySessionChange)changeSession1;

		//new variable element
		HAPStoryChangeItemElementNew newVariableChange = buildNewVariableChange(changeSession, dataDefinition, variableInfo, HAPConstantShared.IO_DIRECTION_BOTH);
		
		//append to parent
		changeSession.addChangeConnectionNew(parentRef, newVariableChange.getElementId(), new HAPStoryChangeInfoConnectionContainer(HAPStoryElementWithVariable.getAddVariableChildPath(variableInfo.getName())));

		return newVariableChange;
	}

	public static HAPStoryChangeItemElementNew buildNewVariableChange(HAPSessionChange changeSession1, HAPDataDefinition dataDefinition, HAPEntityInfo variableInfo, String ioDirection) {
		HAPStorySessionChange changeSession = (HAPStorySessionChange)changeSession1;

		//variable element
		HAPStoryElementAccessoryVariable variableEle = new HAPStoryElementAccessoryVariable(variableInfo);
		HAPStoryChangeItemElementNew newVariableChange = changeSession.addChangeItemNew(variableEle);

		//end point element
		HAPStoryElementEndPointIO endPointEle = new HAPStoryElementEndPointIOVariable(dataDefinition, ioDirection);
		HAPStoryChangeItemElementNew newEndpointChange = changeSession.addChangeItemNew(endPointEle);
		changeSession.addChangeConnectionNew(newVariableChange.getElementId(), newEndpointChange.getElementId(), new HAPStoryChangeInfoConnectionContainer(new HAPPath(HAPStoryElementWithEndPoint.CHILD_ENDPOINT)));

		return newVariableChange;
	}


	public static HAPStoryChangeItemElementNew buildNewCommandChange(HAPSessionChange changeSession1, HAPInteractiveTask taskInterface, HAPEntityInfo commandInfo) {
		HAPStorySessionChange changeSession = (HAPStorySessionChange)changeSession1;

		HAPStoryChangeItemElementNew newCommandChange = changeSession.addChangeItemNew(new HAPStoryElementAccessoryCommand(taskInterface, commandInfo));
		
		//build request end point in command
		for(HAPDefinitionParmRequest parmDef : taskInterface.getRequestParms()) {
			HAPStoryChangeItemElementNew newParmChange = buildNewVariableChange(changeSession, parmDef.getDataDefinition(), parmDef, HAPConstantShared.IO_DIRECTION_IN);
			changeSession.addChangeConnectionNew(newCommandChange.getElementId(), newParmChange.getElementId(), new HAPStoryChangeInfoConnectionContainer(HAPStoryElementAccessoryCommand.getAddRequestParmChildPath(parmDef.getName())));
		}
		
		//build response end point in command
		for(HAPInteractiveResultTask result : taskInterface.getResult()) {
			for(HAPDefinitionParmResponse output : result.getOutput()) {
				HAPStoryChangeItemElementNew newParmChange = buildNewVariableChange(changeSession, output.getDataDefinition(), output, HAPConstantShared.IO_DIRECTION_OUT);
				changeSession.addChangeConnectionNew(newCommandChange.getElementId(), newParmChange.getElementId(), new HAPStoryChangeInfoConnectionContainer(HAPStoryElementAccessoryCommand.getAddResponseParmChildPath(result.getName(), output.getName())));
			}
		}
		
		return newCommandChange;
	}
	
}
