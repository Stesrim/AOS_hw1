package com.example.generation;

import java.util.ArrayList;
import java.util.List;

import com.example.model.PageAccess;

public class LocalityG extends RefG {

    public LocalityG(String name) {
        super(name);
    }
    @Override
    public List<PageAccess> generate(int minPageNumber, int maxPageNumber, int length){
        List<PageAccess> list = new ArrayList<>();
        //總長度的 1/200 ~ 1/100
        int minLength = length / 200; //150,000 / 200 = 750
        int maxLength = length / 100; //150,000 / 100 = 1500
        int lengthRange = maxLength - minLength + 1;
        int localitySize = 20; //每個內部集中存取的頁面數量(以20為單位切)

        //不斷增加直到總長度達到要求
        while(list.size() < length){
            //隨機決定這次長度(750 ~ 1,500)
            int currentLength = minLength + this.random.nextInt(lengthRange);
            //避免出現 第一次取的頁數在1481以上的情況發生(防止有page超過1500的情況發生)
            int maxBase = Math.max(minPageNumber, maxPageNumber - localitySize + 1); //1481
            int basePage = this.random.nextInt(maxBase - minPageNumber + 1) + 1;     //((0 ~ 1480) + 1 ) -> 所以會生成出1~1481的數字 
            //在整個currentLength，重複在小區域(basePage, basePage + 19)加頁數
            for(int i = 0; i < currentLength && list.size() < length; i++){ //超出邊界直接停掉
                //區域內隨機抽樣頁面
                int pageNumber = basePage + this.random.nextInt(localitySize);
                //決定是write or read write 20% read 80%
                int random = this.random.nextInt(10);
                boolean isWrite = false;
                if(random >= 8){
                    isWrite = true;
                }
                list.add(new PageAccess(pageNumber, isWrite));
            }
        }

        return list;
    }
}