/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

/**
 *
 * @author Lenovo
 */
import java.io.*;

public class Patient  implements Serializable
{

    private static final long serialVersionUID = 1L;
    private String idPat1;
    private String nomCompletPat1;
    private String adressePat1;
    private String sexePat1;
    private int telPat1;
    private String role1;
    private String username;
    private String password;
    public Patient (String string, String string1, String string2, String string3, int aInt, String string4, String string5, String string6){

    }
    public Patient  (String idPat1, String nomCompletPat1, String adressePat1, String sexePat1, int telPat1,String username, String password)

    {

        this.idPat1=idPat1;
        this.nomCompletPat1=nomCompletPat1;
        this.adressePat1=adressePat1;
        this.sexePat1=sexePat1;
        this.role1=role1;
        this.telPat1=telPat1;
       this.username=username;
       this.password=password;
    }
    public String getusername()
    {return username;
    }
        public String getpassword()
    {return password;
    }
    public String getRole(){
        return role1;
    }
    public String getidPat(){
        return idPat1;
    }
    public String getnomCompletPat(){
        return nomCompletPat1;
    }
    public String getadressePat(){
        return adressePat1;
    }
    public String getsexePat(){
        return sexePat1;
    }
    public int gettelPat(){
        return telPat1;
    }}