package com.example.algorithm;

import java.util.List;

import com.example.data.Data;

import com.example.model.PageAccess;

public abstract class Algorithm{
    protected  String name;
    protected int frameSize;
    protected int pageFault;
    protected int interrupt;
    protected int diskWrite;

    //初始化命名
    public Algorithm(String name){
        this.name = name;
    }
    //使用一個執行的概念讓每一個演算法自定義(override)
    public abstract Data execute(List<PageAccess> data);
    //getter
    public int getPageFault(){
        return this.pageFault;
    }

    public int getInterrupt(){
        return this.interrupt;
    }

    public int getDiskWrite(){
        return this.diskWrite;
    }

    public int getFrameSize(){
        return this.frameSize;
    }

    public String getName(){
        return this.name;
    }

    //重新定義大小與重置計數器
    public void reset(int frameSize){
        this.pageFault = 0;
        this.interrupt = 0;
        this.diskWrite = 0;
        this.frameSize = frameSize;
    }

    public void show(){
        System.out.println("Page Faults: " + this.pageFault);
        System.out.println("Interrupts: " + this.interrupt);
        System.out.println("Disk Writes: " + this.diskWrite);
    }

    
}