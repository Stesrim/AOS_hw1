package com.example.algorithm;

import java.util.LinkedList;
import java.util.List;

import com.example.data.Data;
import com.example.model.PageAccess;

public class ESC extends Algorithm{
    //實作ref& dirtyBit 的細節
    private List<PageDetail> frames;
    public int victimIndex;
    //裡面有ref& dirtyBit & page
    public static class PageDetail{
        int page;
        boolean ref;
        boolean dirtyBit;
        
        public PageDetail(int page, boolean ref, boolean dirtyBit){
            this.page = page;
            this.ref = ref;
            this.dirtyBit = dirtyBit;
        }
    }

    public ESC(String name){ 
        super(name);
    }

    @Override
    public void reset(int frameSize){
        //用定義在algorithm的reset來重製大小
        super.reset(frameSize);
        //因為可能要踢中間的 所以用List
        this.frames = new LinkedList<>();
        this.victimIndex = 0;
    }

    //實作演算法
    @Override
    public Data execute(List<PageAccess> data){
        for(PageAccess page : data){
            int pageNumber = page.pageNumber;
            boolean isWrite = page.isWrite;
            PageDetail hitPage = findPage(pageNumber);
            if(hitPage == null){                                //page不在裡面的話
                this.interrupt++;                               //增加page fault & interrupt
                this.pageFault++;                           
                if(frames.size() >= this.frameSize){            //frame滿出來的話
                    victimIndex = kickWho(frames);              //找page     
                    frames.set(victimIndex, new PageDetail(pageNumber, true, isWrite));             //把page給換掉
                    this.victimIndex = (victimIndex + 1) % this.frameSize;                              //把指針的位置加一 避免它超出邊界                                        
                }else{                                                                                  //沒滿的話
                    frames.add(new PageDetail(pageNumber, true, isWrite));                          //把新的page加進來
                }
                
            }else{                           //page在裡面的情況
                hitPage.ref = true;          //ref ->true
                if(isWrite){
                    hitPage.dirtyBit = true; //更新他的ref& dirtybit
                }
            }
        }
        //丟一個使用這個方法的結果出去
        return new Data(this.frameSize, this.pageFault, this.diskWrite, this.interrupt);
    }
    //尋找要被踢掉的page
    public int kickWho(List<PageDetail> frames){
        int size = this.frameSize;
        for(int i = 0; i < size; i++){
            int idx = (this.victimIndex + i) % size; //娶她的餘數
            PageDetail p = frames.get(idx);
            if(!p.ref && !p.dirtyBit){ //ref = 0, dirtyBit = 0
                return idx;
            }
        }  
        for(int i = 0; i < size; i++){
            int idx = (this.victimIndex + i) % size;
            PageDetail p = frames.get(idx);
            if(!p.ref && p.dirtyBit) { //ref = 0, dirtyBit = 1
                this.interrupt++;
                this.diskWrite++;
                return idx;
            }else{ //ref = 1, dirty = 1 or 0
                p.ref = false; //將ref清零
            }
        }
        for(int i = 0; i < size; i++){
            int idx = (this.victimIndex + i) % size;
            PageDetail p = frames.get(idx);
            if (!p.ref && !p.dirtyBit) { //ref = 0, dirty = 0
                return idx;
            }
        }
        for(int i = 0; i < size; i++){
            int idx = (this.victimIndex + i) % size;
            PageDetail p = frames.get(idx);
            if (!p.ref && p.dirtyBit) {  //ref = 0, dirty = 1
                this.interrupt++;
                this.diskWrite++;
                return idx;
            }
        }
        return 0;
    }
    //因為寫了一個class 所以用這裡來實作尋找的功能
    public PageDetail findPage(int targetPage){
        for(PageDetail p : frames){
            if (p.page == targetPage){
                return p; //找到回傳這個頁面的物件
            }
        }
        return null; 
    }
}
