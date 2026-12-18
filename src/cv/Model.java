/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package cv;

/**
 *
 * @author USER
 */


public class Model {
    
String message;
String filename;
String folder;
String date;
boolean isLR;
    public Model(String filename,String folder, String date, boolean isLR) {
        this.message = message;
        this.date = date;
        this.isLR = isLR;
        this.filename=filename;
        this.folder=folder;
    }

    public String getFolder() {
        return folder;
    }

    public void setFolder(String folder) {
        this.folder = folder;
    }

    public String getFilename() {
        return filename;
    }

  

 
    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public boolean isIsLR() {
        return isLR;
    }

    public void setIsLR(boolean isLR) {
        this.isLR = isLR;
    }

    @Override
    public String toString() {
        return filename; 
    }
    
}
