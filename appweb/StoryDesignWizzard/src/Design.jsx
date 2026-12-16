import { useState, useReducer, useEffect, useRef } from 'react'
import { useSearchParams, useNavigate } from 'react-router-dom'
import './Design.css'
import { newDesignService, getDesignService, nextStepDesignService } from './Service'
import { DesignContext, DesignDispatchContext, CacheContext } from './DesignContext'
import { designReducer, initialState, newDesign, updateDesignGlobal, nextStep, lastStep } from './reducers/designReducer';
import { stateUtility, commonUtility } from './Utility';
import Step from './Step'
import { setGlobalLoading } from './globalLoading'
import { setGlobalError } from './globalError'

export default function Design() {
  const [designState, designDispatch] = useReducer(designReducer, initialState);
  const cacheRef = useRef({});
  let [searchParams] = useSearchParams();
  let navigate = useNavigate();

  useEffect(() => {
    var node_COMMONATRIBUTECONSTANT = nosliw.getNodeData("constant.COMMONATRIBUTECONSTANT");
    setGlobalLoading(true);

    let createNewDesign = function(){
      newDesignService().then((response) => {
        let designId = response.data.data[node_COMMONATRIBUTECONSTANT.STORYBUILDERRESPONSE_DESIGNID];
        designDispatch(newDesign(designId, response.data.data[node_COMMONATRIBUTECONSTANT.STORYBUILDERRESPONSE_STEPINFO]));
        navigate("?id="+commonUtility.buildDesignIdKey(designId));
      }).catch((error) => {
        console.error(JSON.stringify(error));
        setGlobalError('Error, please try again later');
      }).finally(() => {
        setGlobalLoading(false);
      });
    };


    let designIdParm = searchParams.get("id");
    if(designIdParm==undefined){
      //new design
      createNewDesign();
    }
    else if(designIdParm!=commonUtility.buildDesignIdKey(designState.designId)){
      getDesignService(commonUtility.parsDesignIdKey(designIdParm)).then((response) => {
        var designResponse = response.data.data;
        if(designResponse!=undefined){
            var designId = designResponse[node_COMMONATRIBUTECONSTANT.STORYBUILDERRESPONSE_DESIGNID];
            var steps = designResponse[node_COMMONATRIBUTECONSTANT.STORYBUILDERRESPONSE_STEPINFO];
            var currentStepIndex = designResponse[node_COMMONATRIBUTECONSTANT.STORYBUILDERRESPONSE_CURRENTSTEP];
            designDispatch(updateDesignGlobal(designId, steps, currentStepIndex));
        }
        else{
          //new design
          createNewDesign();
        }
      }).catch((error) => {
        console.error(JSON.stringify(error));
        setGlobalError('Error, please try again later');
      }).finally(() => {
        setGlobalLoading(false);
      });
    }
    else{

    }
  }, [searchParams]);

  const designSteps = designState.steps;
  const currentStep = designSteps ? designSteps[designState.currentStepUI] : undefined;

  return (
    <>
      <div className="wizard-container">
        <div className="wizard-card">
          <div className="progress-bar">


            {designSteps.map((step, index) => {
              return (<div className={`step-wrapper`} key={index}>
                <div className={`step-arrow ${designState.currentStepUI >= index ? 'active' : ''}`}>
                  <span className="step-arrow-text">{stateUtility.getStepDisplayInfo(step).name}</span>
                </div>
                <div className="step-tooltip">{stateUtility.getStepDisplayInfo(step).description}</div>
              </div>);
            })}

          </div>
          <div>
            <DesignContext value={designState}>
              <DesignDispatchContext value={designDispatch}>
                <CacheContext value={cacheRef}>

                  <div className="form-container">

                    <Step></Step>
                  </div>
                </CacheContext>
              </DesignDispatchContext>
            </DesignContext>
          </div>

        </div>
      </div>

    </>
  )
}
