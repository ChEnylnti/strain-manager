import type { StageConfig } from '@/types/project'

export const stageConfigs: StageConfig[] = [
  {
    no: 1,
    title: '引物订购',
    description: '订购信息、引物序列、设计文档',
    color: '#e3f2fd',
    textColor: '#0d47a1',
  },
  {
    no: 2,
    title: '大肠杆菌转化',
    description: '构建方法、PCR、测序验证',
    color: '#f3e5f5',
    textColor: '#4a148c',
  },
  {
    no: 3,
    title: '曲霉转化',
    description: '转化方法、筛选结果、菌落图片',
    color: '#fffde7',
    textColor: '#bf360c',
  },
  {
    no: 4,
    title: '发酵检测',
    description: '活力描述、产物浓度、显微图片',
    color: '#e8f5e9',
    textColor: '#1b5e20',
  },
  {
    no: 5,
    title: '保种',
    description: '保种编号、日期、位置',
    color: '#ffebee',
    textColor: '#b71c1c',
  },
  {
    no: 6,
    title: '单菌落检测',
    description: '复苏结果、PCR、测序验证',
    color: '#e0f7fa',
    textColor: '#006064',
  },
  {
    no: 7,
    title: '单菌落保种',
    description: '最终保种编号、日期、关联记录',
    color: '#ede7f6',
    textColor: '#311b92',
  },
]

export function getStageConfig(stageNo: number) {
  return stageConfigs.find((stage) => stage.no === stageNo)
}
