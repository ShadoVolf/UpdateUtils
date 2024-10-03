/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package updateutils;

import Servers.Apps.Connect;
import Servers.Apps.Send;
import java.util.HashMap;
import java.util.Vector;

/**
 *
 * @author dima
 */
public class Update {
private final String IP;
private final String Port;
private final String ServerType;
private final HashMap LocalFile;
private String ProgramTypeID;
public Update(String server,String ip,String port,HashMap file){
    IP=ip;
    Port=port;
    ServerType=server;
    LocalFile=file;
   ProgramTypeID= getProgramTypeID();
}
public boolean isNeedUpdate(){
    boolean result=false;
    if (ServerType.equals("HTTP")){
        HashMap data = new HashMap();
        data.put("Value", "test");
        data.put("ID",ProgramTypeID);
        data.put("MD5", LocalFile.get("MD5"));
        data.put("Version",LocalFile.get("Version"));
        Vector tempdata = new Vector();
        tempdata.addElement(data);
        Vector temp=(Vector)Send.Data(tempdata, "IsUpToDate", IP, Integer.valueOf(Port));
        HashMap tt= (HashMap)temp.get(0);
        result=(boolean)tt.get("NeedUpdate");
    }
    else {
        result=false;
    }
    
    return result;
}
public String getProgramTypeID(){
    String result = null;
    if (ServerType.equals("HTTP")){
        result=(String)Send.Data(LocalFile.get("ProgramType").toString(), "GetProgramTypID", IP, Integer.valueOf(Port));
    }
    return result;
}
public String getProgramID(){
    String result = null;
    if (ServerType.equals("HTTP")){
        HashMap data = new HashMap();
        data.put("Type", ProgramTypeID);
        data.put("IP", Utils.Utyl.getIPLocal());
       result=(String)Send.Data(LocalFile.get("ProgramType").toString(), "getProgramID", IP, Integer.valueOf(Port)); 
    }
    if (result==null){
        result=RigisterProgram();
    }
    return result;
}
public String RigisterProgram(){
    String result = null;
    if (ServerType.equals("HTTP")){
       HashMap data = new HashMap();
       data.put("IP", Utils.Utyl.getIPLocal());
       data.put("Serial", "000");
       data.put("Type", LocalFile.get("ProgramType").toString());
       result=(String)Send.Data(data, "RegProgramID", IP, Integer.valueOf(Port));
    }
    return result;
}
 
}
