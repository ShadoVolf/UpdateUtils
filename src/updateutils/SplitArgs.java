/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package updateutils;

import java.util.HashMap;

/**
 *
 * @author dima
 */
public class SplitArgs {
    public HashMap splitarg(String[] args){
        HashMap result = new HashMap();
        for (int i=0; i<args.length;i++){
            if (args[i].equals("-ID")){
                result.put("ID", args[i+1]);
            }
            if (args[i].equals("-S")){
                result.put("IP", args[i+1]);
                result.put("Port", args[i+2]);
            }
            if (args[i].equals("-E")){
                result.put("File", args[i+1]);
            }
            if (args[i].equals("-P")){
                result.put("ProgramFile", args[i+1]);
            }
        }
        return result;
    }
}
