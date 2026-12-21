package com.nosliw.core.application.entity.datasource;

import java.io.InputStream;
import java.net.URI;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

import org.json.JSONArray;
import org.json.JSONObject;

import com.nosliw.common.clss.HAPClassFilter;
import com.nosliw.common.info.HAPUtilityEntityInfo;
import com.nosliw.common.serialization.HAPSerializationFormat;
import com.nosliw.common.serialization.HAPServiceParseEntity;
import com.nosliw.common.utils.HAPUtilityFile;
import com.nosliw.common.utils.HAPUtilityFileNio;
import com.nosliw.core.application.common.datasource.HAPProviderService;
import com.nosliw.core.application.common.datasource.HAPServiceProfile;

public class HAPImporterDataSourceDefinition {

	public static List<HAPInfoService> loadDataSourceDefinition(HAPServiceParseEntity entityParseService, String path) {
		List<HAPInfoService> out = new ArrayList<HAPInfoService>();

		Path dataSourceRoot = Paths.get(URI.create(path));
		if(!HAPUtilityFileNio.isPathExists(dataSourceRoot) || !HAPUtilityFileNio.isDictory(dataSourceRoot)) {
			return out;
		}

		for(Path dataSourceFolder : HAPUtilityFileNio.getChildrenSortedByName(dataSourceRoot)) {
			if(!HAPUtilityFileNio.isDictory(dataSourceFolder)) {
				continue;
			}

			Path serviceJsonFile = dataSourceFolder.resolve("service.json");
			if(!HAPUtilityFileNio.isFile(serviceJsonFile)) {
				continue;
			}

			try {
				String content = HAPUtilityFileNio.readFile(serviceJsonFile);
				if(content == null) {
					continue;
				}

				JSONArray serviceDefArray = new JSONArray(content);
				for(int i = 0; i < serviceDefArray.length(); i++) {
					JSONObject serviceDefJson = serviceDefArray.getJSONObject(i);
					if(HAPUtilityEntityInfo.isEnabled(serviceDefJson)) {
						JSONObject profileJsonObj = serviceDefJson.optJSONObject(HAPInfoService.PROFILE);
						if(HAPUtilityEntityInfo.isEnabled(profileJsonObj)) {
							HAPServiceProfile serviceProfile = HAPServiceProfile.parse(profileJsonObj, entityParseService);

							JSONObject runtimeJsonObj = serviceDefJson.optJSONObject(HAPInfoService.RUNTIME);
							HAPInfoServiceRuntime serviceRuntime = new HAPInfoServiceRuntime();
							serviceRuntime.buildObject(runtimeJsonObj, HAPSerializationFormat.JSON);

							out.add(new HAPInfoService(serviceProfile, serviceRuntime));
						}
					}
				}
			}
			catch(Throwable e) {
				e.printStackTrace();
			}
		}

		return out;
	}

	
	public static List<HAPInfoService> loadDataSourceDefinition1(HAPServiceParseEntity entityParseService) {
		List<HAPInfoService> out = new ArrayList<HAPInfoService>();

		/*
		for(String serviceClasse : serviceClasses) {
			Class cls;
			try {
				cls = Class.forName(serviceClasse);
				List<HAPBlockValue> dataSourceDefs = loadDataSourceDefinition(cls);
				for(HAPBlockValue dataSourceDef : dataSourceDefs) {
					out.add(dataSourceDef);
				}
			} catch (ClassNotFoundException e) {
				e.printStackTrace();
			}
		}
		*/
		
		new HAPClassFilter(){
			@Override
			protected void process(Class cls, Object data) {
				List<HAPInfoService> dataSourceDefs = loadDataSourceDefinition(cls, entityParseService);
				out.addAll(dataSourceDefs);
			}

			@Override
			protected boolean isValid(Class cls) {
				Class[] interfaces = cls.getInterfaces();
				for(Class inf : interfaces){
					if(inf.getName().equals(HAPProviderService.class.getName())){
						return true;
					}
				}
				return false;
			}
		}.process(null);
	
		return out;
	}
	
	private static List<HAPInfoService> loadDataSourceDefinition(Class cls, HAPServiceParseEntity entityParseService){
		List<HAPInfoService> out = new ArrayList<HAPInfoService>();
		try{
			InputStream inputStream = cls.getResourceAsStream("service.ds");
			if(inputStream!=null) {
				String content = HAPUtilityFile.readFile(inputStream);
				JSONArray serviceDefArray = new JSONArray(content);
				for(int i=0; i<serviceDefArray.length(); i++) {
					JSONObject serviceDefJson = serviceDefArray.getJSONObject(i);
					if(HAPUtilityEntityInfo.isEnabled(serviceDefJson)) {
						JSONObject profileJsonObj = serviceDefJson.optJSONObject(HAPInfoService.PROFILE);
						if(HAPUtilityEntityInfo.isEnabled(profileJsonObj)) {
							//service profile
							HAPServiceProfile serviceProfile = HAPServiceProfile.parse(profileJsonObj, entityParseService); 
							
							//service runtime
							JSONObject runtimeJsonObj = serviceDefJson.optJSONObject(HAPInfoService.RUNTIME);
							HAPInfoServiceRuntime serviceRuntime = new HAPInfoServiceRuntime();
							serviceRuntime.buildObject(runtimeJsonObj, HAPSerializationFormat.JSON);
							
							out.add(new HAPInfoService(serviceProfile, serviceRuntime));
						}
					}
				}
			}
		}
		catch(Throwable e){
			e.printStackTrace();
		}
		return out;
	}
}