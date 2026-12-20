package com.example.generation;

import java.util.ArrayList;
import java.util.List;

import com.example.model.PageAccess;

public class RandomG extends RefG{

    public RandomG(String name){
        super(name);
    }

    @Override //最小值 最大值以及次數
    public List<PageAccess> generate(int minPageNumber, int maxPageNumber, int length){
        List<PageAccess> list = new ArrayList<>();
        //計算頁面號碼範圍區間的大小
        int range = maxPageNumber - minPageNumber + 1;
        for(int i = 0; i < length; i++){
            //隨機頁數
            int pageNumber = minPageNumber + this.random.nextInt(range);
            //決定是write or read write 20% read 80%
            int random = this.random.nextInt(10);
            boolean isWrite = false;
            if(random >= 8){
                isWrite = true;
            }
            //放進去
            list.add(new PageAccess(pageNumber, isWrite));
        }

        return list;
    }
}