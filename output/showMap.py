import pandas as pd
import matplotlib.pyplot as plt
import seaborn as sns
import os

# 建立輸出圖表的資料夾
os.makedirs('output/charts', exist_ok=True)

#讀取產出的CSV檔
df = pd.read_csv('output/results.csv')

#設定圖表風格
sns.set_theme(style="whitegrid")

generators = df['WorkloadGenerator'].unique()
metrics = ['PageFaults', 'DiskWrites', 'Interrupts']

print("生成實驗數據圖表")

for gen in generators:
    gen_df = df[df['WorkloadGenerator'] == gen]
    
    #為每個指標生成獨立折線圖
    for metric in metrics:
        plt.figure(figsize=(8, 5))
        sns.lineplot(data=gen_df, x='FrameSize', y=metric, hue='Algorithm', style='Algorithm', markers=True, dashes=False, linewidth=2.5, markersize=8)
        plt.title(f'{metric}', fontsize=14, fontweight='bold', pad=12)
        plt.xlabel('Memory Frame Size', fontsize=12)
        plt.ylabel(metric, fontsize=12)
        plt.legend(title='Algorithm', bbox_to_anchor=(1.05, 1), loc='upper left')
        plt.tight_layout()
        #存圖表
        filename = f'output/charts/{gen}_{metric}.png'
        plt.savefig(filename, dpi=200, bbox_inches='tight')
        plt.close()
print("圖表已成功生成")