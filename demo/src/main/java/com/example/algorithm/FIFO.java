package com.example.algorithm;

import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import java.util.Set;

import com.example.data.Data;
import com.example.model.PageAccess;

public class FIFO extends Algorithm{
    //用queue 來實作fifo
    private Queue<Integer> frames;
    //計入dirtybit(write)的page
    private Set<Integer> dirtyPages;
    
    public FIFO(String name){ 
        super(name);
    }

    @Override
    public void reset(int frameSize){
        //用定義在algorithm的reset來重製大小
        super.reset(frameSize);
        this.frames = new LinkedList<>();
        this.dirtyPages = new HashSet<>();
    }

    //實作演算法
    @Override
    public Data execute(List<PageAccess> data){
        for(PageAccess page : data){
            int pageNumber = page.pageNumber;
            boolean isWrite = page.isWrite;
            if(!frames.contains(pageNumber)){               //page不在裡面的話
                this.interrupt++;                           //增加page fault & interrupt
                this.pageFault++;                           
                if(frames.size() >= this.frameSize){        //frame滿出來的話
                    int victim = frames.poll();             //把最早進來的page給踢掉 
                    if(dirtyPages.contains(victim)){        //如果被踢出去的page有writed過的話      
                        this.diskWrite++;                   //增加disk write & interrupt
                        this.interrupt++;
                        dirtyPages.remove(victim);          //把write的page給移出清單
                    }                        
                }
                frames.add(pageNumber);                     //把新的page加進來
            }
            if(isWrite){                                    //如果是write的page
                dirtyPages.add(pageNumber);                 //把他加到dirtyPage的清單
            }
        }
        //丟一個使用這個方法的結果出去
        return new Data(this.frameSize, this.pageFault, this.diskWrite, this.interrupt);
    }
}
