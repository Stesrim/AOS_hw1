package com.example.algorithm;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import java.util.Set;

import com.example.data.Data;
import com.example.model.PageAccess;

public class Custom extends Algorithm{
    //想法 : 我想要把1500的page拆成 15等分 然後以每100個計入他們的分布次數 然後把優先級最低的給踢掉並且還會動態更新 並且會把重複出現的給排到最新的地方
    private List<Integer> frames;
    //計入dirtybit(write)的page
    private Set<Integer> dirtyPages;

    //計入page被計入的次數 (0 ~ 14 區，每區 100 頁)
    private int[] tierCounts;

    //以前frameSize個被存進去的page
    private Queue<Integer> recentWindow;
    
    public Custom(String name){ 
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
        this.tierCounts = new int[15];
        this.recentWindow = new ArrayDeque<>();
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
                    int victim = kickWho();                 //找page     
                    frames.remove((Object)victim);          //把page給踢掉
                    if(dirtyPages.contains(victim)){        //如果被踢出去的page有writed過的話      
                        this.diskWrite++;                   //增加disk write & interrupt
                        this.interrupt++;
                        dirtyPages.remove(victim);          //把write的page給移出清單
                    }
                }                                                                       
                frames.add(pageNumber);                     //把新的page加進來
            }else{
                //如果是相同的頁面進來會把她拉到最新放入的頁面
                frames.remove((Object)pageNumber);
                frames.add(pageNumber);
            }
            if(isWrite){                                    //如果是write的page
                dirtyPages.add(pageNumber);                 //把他加到dirtyPage的清單
            }
            //最後做舊的&新的權重給刪除以及增加
            updateState(pageNumber);
        }
        //丟一個使用這個方法的結果出去
        return new Data(this.frameSize, this.pageFault, this.diskWrite, this.interrupt);
    }
    //尋找要被踢掉的page 方法先找分區最少的&不是dirtypage的 
    //如果找不到 再找第一個出現的clean page 
    //再找不到的話(機率很低) 就找去分區最少的抓一個dirtypage出來
    public int kickWho(){
        int lowestTier = -1;
        //設個比100大的數字就好
        int minCount = 105;
 
        //從目前在frames中的page，找出累積存取次數最低的分區
        //可以避免抓到分區最少的完全沒人
        for(int p : this.frames){
            int tier = (p - 1) / 100;               //替他分類
            if(this.tierCounts[tier] < minCount){   //如果他為最小的話更新他
                minCount = this.tierCounts[tier];
                lowestTier = tier;
            }
        }
        //去最低分區找不是dirtypage的
        for(int p : this.frames){
            int tier = (p - 1) / 100;
            if(tier == lowestTier && !this.dirtyPages.contains(p)){    //抓不是dirtypage & 最低的分區
                return p;
            }
        }
        //找第一個出現的clean page
        for(int p : this.frames){
            if(!this.dirtyPages.contains(p)){ //第一個出現的cleanpage
                return p;
            }
        }
        //如果都沒重的話 就去分區最低的抓dirtypage
        for(int p : this.frames){
            int tier = (p - 1) / 100;
            if(tier == lowestTier){
                return p;
            }
        }
        return 0;
    }
    //更新權重的狀態 
    public void updateState(int pageNumber){
        // 計算屬於 15 等分中的哪一區 (0 ~ 14)
        int newOne = (pageNumber - 1) / 100; //因為是設定1~100/101 ~ 200...  所以要-1
        //新頁面進入視窗，對應分區+1
        recentWindow.add(pageNumber);
        tierCounts[newOne]++;
        //超過頁面size次存取時，移出最舊的頁面，對應分區-1
        if(recentWindow.size() > frameSize){
            int oldestPage = recentWindow.poll();  //抓出最舊的頁面
            int oldOne = (oldestPage - 1) / 100;
            tierCounts[oldOne]--;
        }
    }
    // //因為寫了一個class 所以用這裡來實作尋找的功能
    // public PageAccess findPage(int targetPage){
    //     for (PageAccess p : frames){
    //         if (p.pageNumber == targetPage){
    //             return p; //找到回傳這個頁面的物件
    //         }
    //     }
    //     return null; 
    // }
    

}
