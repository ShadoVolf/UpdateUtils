/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package updateutils;

import Servers.Apps.Send;
import java.io.File;
import java.io.IOException;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 *
 * @author dima
 */
public class Update {
private final String IP;
private final int Port;
//private final String ServerType;
//private String ProgramTypeID;
private final String ID;
public Update(String Program_ID, String server,String ip,int port){
   IP=ip;
   Port=port;
   //ServerType=server;
   ID = Program_ID;
   //ProgramTypeID= getProgramTypeID();
}
/**
 * Получает список файлов для проверки обновления включая библиотеки
 * @param IP_Local -  IP адрес текущего компьютера
 * @return 
 */
public ArrayList getFilesList(String IP_Local){
    ArrayList result;
    HashMap sendata = new HashMap();
    sendata.put("IP", IP_Local);
    sendata.put("ID", ID);
    sendata.put("Command", "List");
    HashMap temp=(HashMap)Send.Data(sendata, "Update", IP, Port);
    result= (ArrayList) temp.get("List");
    
    return result;
}
/**
 * Получает информацию по файлу
 * @param FileName
 * @return 
 */
private HashMap getFileINF(String FileName){
    //System.out.println(FileName);
    String Name=DiskUtils.FilesUtils.CurrentDir()+FileName;
    //System.out.println(Name);
    HashMap result = new HashMap();
    result.put("Name",FileName);
    try {
        HashMap MD5 =DiskUtils.FilesUtils.GetMD5String(Name);
         if (MD5.get("MD5")!=null){
            result.put("MD5", MD5.get("MD5").toString());
            result.put("Size", MD5.get("Size").toString());
        }
        else {
           result.put("MD5", 0);
            result.put("Size", 0); 
        }
    } catch (IOException ex) {
        Logger.getLogger(Update.class.getName()).log(Level.SEVERE, null, ex);
    } catch (NoSuchAlgorithmException ex) {
        Logger.getLogger(Update.class.getName()).log(Level.SEVERE, null, ex);
    }
    
    return result;
}
/**
 * Формирует полную таблицу с данными локальных файлов
 * @param data
 * @return 
 */
public ArrayList getFilesINF(ArrayList data){
    ArrayList result = new ArrayList();
    Iterator it = data.iterator();
    //System.out.println(data);
    while (it.hasNext()){ //Цикл по всем файлам
        HashMap temp = (HashMap)it.next();
        String FileName;
        if (temp.get("Folder")!=null){
            FileName = temp.get("Folder").toString()+"\\"+temp.get("Name").toString();
        }
        else {
            FileName = temp.get("Name").toString();
        }
        HashMap temp_rez = getFileINF(FileName); // получаем данные на файл
        
        temp.put("MD5_Local", temp_rez.get("MD5").toString());
        temp.put("Size_Local", temp_rez.get("Size").toString());
        if (temp.get("MD5").toString().equals(temp_rez.get("MD5").toString())){
            temp.put("Update", "True");
        }
        else{
           temp.put("Update", "False"); 
        }
        result.add(temp);
    }
    
    return result;
}

/**
 * Получает обновленнные файлы
 * @param FileINF
 * @param IP_Local
 * @return 
 */
public ArrayList getFilesUpdated(ArrayList FileINF, String IP_Local){
    ArrayList result;
    Iterator it = FileINF.iterator();
    ArrayList INF = new ArrayList();
    while (it.hasNext()){
        HashMap temp = (HashMap)it.next();
        if (temp.get("Update").toString().equals("False")){
            INF.add(temp);
        }
    }
    HashMap sendata = new HashMap();
    sendata.put("IP", IP_Local);
    sendata.put("ID", ID);
    sendata.put("Command", "GetFiles");
    sendata.put("INF", INF);
    HashMap temp=(HashMap)Send.Data(sendata, "Update", IP, Port);
    result= (ArrayList) temp.get("List");
    return result;
}
/**
 * Сохраняет файлы обновления на диск в рабочую директорию
 * Если файл не существует записывает его если он есть записывает его с добавлением _Update к имени файла
 * расширение файлов jar
 * @param data 
     * @return   Список файлов для программы обновления
 */
public ArrayList SaveUpdatedFiles(ArrayList data){
    ArrayList result = new ArrayList();
    Iterator it = data.iterator();
    String Name = "";
    String Name1=DiskUtils.FilesUtils.CurrentDir(); // Получаем путь к файлам
    while (it.hasNext()){
        HashMap temp = (HashMap)it.next();
        HashMap out = new HashMap();
        if (temp.get("Folder")!=null){
            Name = Name1+"\\"+temp.get("Folder").toString();
        }else {
             Name = Name1;
        }
        String FileName = Name+"//"+temp.get("Name").toString(); //Получаем названием файла
        File file = new File(FileName); 
        if (file.exists()){
            FileName = DiskUtils.FilesUtils.getFileNameWithoutExtension(temp.get("Name").toString())+"_Update"+".jar";
            out.put("Name",temp.get("Name").toString());
            out.put("Name_Update",FileName);
            out.put("Path",Name); 
            result.add(out);
        }
        else {
            FileName = temp.get("Name").toString();
        }
        HashMap FileData = new HashMap();
        FileData.put("Name", FileName);
        FileData.put("File", temp.get("Bin"));
        
        
        DiskUtils.FilesUtils ff =  new DiskUtils.FilesUtils();
        try {
            ff.saveToDisk(FileData, Name);
        } catch (IOException ex) {
            Logger.getLogger(Update.class.getName()).log(Level.SEVERE, null, ex);
        }
        
    }
    return result;
}

 
}
