package com.example.generation;

import java.util.ArrayList;
import java.util.List;

import com.example.model.PageAccess;

public class CustomG extends RefG{

    public CustomG(String name){
        super(name);
    }
    //Pareto Hotspot Model 80%的記憶體存取集中在20%的熱點頁面剩下20%的記憶體存取在80%的其餘頁面
    @Override
    public List<PageAccess> generate(int minPageNumber, int maxPageNumber, int length){
        List<PageAccess> list = new ArrayList<>();
        int totalPages = maxPageNumber - minPageNumber + 1;

        //定義前20%的頁面為熱區 > 300
        int hotPageCount = totalPages / 5;
        //將300頁熱點分為3個區塊，每個區塊100頁
        int eachHotPageSize = hotPageCount / 3;
        //這邊是隨便找位置分的
        int h1 = minPageNumber;                            //1
        int h2 = minPageNumber + (totalPages * 4 / 10);    //601
        int h3 = minPageNumber + (totalPages * 8 / 10);    //1201
        for (int i = 0; i < length; i++){
            int pageNumber;
            //80%機率存取熱區
            int hOrC = this.random.nextInt(100);
            if (hOrC < 80){
                //從3個熱點區塊中選一個區域放入
                int clusterChoice = this.random.nextInt(3);
                if (clusterChoice == 0) {
                    pageNumber = h1 + this.random.nextInt(eachHotPageSize); //1~100
                }else if(clusterChoice == 1) {
                    pageNumber = h2 + this.random.nextInt(eachHotPageSize); //601~700
                }else{
                    pageNumber = h3 + this.random.nextInt(eachHotPageSize); //1201~1300
                }
            }else{ 
                //剩下20%機率存取冷門區域 
                do{
                    pageNumber = minPageNumber + this.random.nextInt(totalPages);//1 + (0~1499) -> 1 ~ 1500 
                }while(isHot(pageNumber, h1, h2, h3, eachHotPageSize));          //如果不再熱區裡面才給他過不然就重生
            }
            int random = this.random.nextInt(10);
            boolean isWrite = false;
            if (random >= 8){
                isWrite = true;
            }
            list.add(new PageAccess(pageNumber, isWrite));
        }

        return list;
    }
    //是否為熱區的函數
    public boolean isHot(int page, int h1, int h2, int h3, int size){
        return (page >= h1 && page < h1 + size) || (page >= h2 && page < h2 + size) || (page >= h3 && page < h3 + size);
    }
}