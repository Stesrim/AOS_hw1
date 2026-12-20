package com.example.algorithm;

import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;

import com.example.data.Data;
import com.example.model.PageAccess;

public class MFU extends Algorithm{
    //用List 來實作MFU
    private List<Integer> frames;
    //計入dirtybit(write)的page
    private Set<Integer> dirtyPages;
    //計入page被計入的次數 
    private HashMap<Integer, Integer> pageCount;
    public MFU(String name){ 
        super(name);
    }

    @Override
    public void reset(int frameSize){
        //用定義在algorithm的reset來重製大小
        super.reset(frameSize);
        //因為可能要踢中間的 所以用List
        this.frames = new LinkedList<>();
        this.dirtyPages = new HashSet<>();
        //要計入page被刷進去幾次
        this.pageCount = new HashMap<>();
    }

    //實作演算法
    @Override
    public Data execute(List<PageAccess> data){
        for(PageAccess page : data){
            int pageNumber = page.pageNumber;
            boolean isWrite = page.isWrite;
            if(!frames.contains(pageNumber)){                 //page不在裡面的話
                this.interrupt++;                             //增加page fault & interrupt
                this.pageFault++;                           
                if(frames.size() >= this.frameSize){          //frame滿出來的話
                    int victim = whoIsBiggest(frames);        //找出現頻率最高的page 
                    frames.remove((Object)victim);            //把出現頻率最高的page給踢掉
                    pageCount.remove(victim);                                  //把page的計入次數給清掉
                    if(dirtyPages.contains(victim)){                           //如果被踢出去的page有writed過的話      
                        this.diskWrite++;                                      //增加disk write & interrupt
                        this.interrupt++;
                        dirtyPages.remove(victim);                             //把write的page給移出清單
                    }                        
                }
                frames.add(pageNumber);                                        //把新的page加進來
                pageCount.put(pageNumber, 1);                            //設定新的page的頻率為1(出現一次)
            }else{
                pageCount.put(pageNumber, pageCount.get(pageNumber) + 1);      //如果在裡面的話出現次數增加一次
            }
            if(isWrite){                                                       //如果是write的page
                dirtyPages.add(pageNumber);                                    //把他加到dirtyPage的清單
            }
        }
        //丟一個使用這個方法的結果出去
        return new Data(this.frameSize, this.pageFault, this.diskWrite, this.interrupt);
    }
    public int whoIsBiggest(List<Integer> frames){
        int max = 0;
        int victimPage = 0;
        for(int count : frames){
            if(pageCount.get(count) > max){             //如果出現的頻率比現在最大的還大
                max = pageCount.get(count);             //計入最大的值&候選要踢的page
                victimPage = count;
            }
        }
        return victimPage;
    }
}
