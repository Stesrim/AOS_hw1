package com.example.model;
//設定每筆數據的格式之後會用一個list裝起來 形成一個數據集
public class PageAccess{
    public int pageNumber;  //頁面號碼 (1 ~ 1500)
    public boolean isWrite; //true代表寫入(Write)，false代表讀取(Read)

    public PageAccess(int pageNumber, boolean isWrite){
        this.pageNumber = pageNumber;
        this.isWrite = isWrite;
    }
}