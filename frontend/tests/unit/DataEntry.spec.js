import { shallowMount, createLocalVue } from '@vue/test-utils'
import DataEntry from '@/views/DataEntry.vue'

// Mock API modules
jest.mock('@/api/system', () => ({
  getSystems: jest.fn(() => Promise.resolve({
    data: [
      { id: 1, name: 'OA系统' },
      { id: 2, name: 'CRM系统' }
    ]
  }))
}))

jest.mock('@/api/period', () => ({
  getPeriods: jest.fn(() => Promise.resolve({
    data: [
      { id: 1, name: '2026-Q1' },
      { id: 2, name: '2026-Q2' }
    ]
  }))
}))

const mockIndicators = [
  { id: 1, name: '智能程度', dimension: '智能', polarity: 'POSITIVE', unit: '个数', qualitativeOptions: null },
  { id: 2, name: '智能覆盖度', dimension: '智能', polarity: 'POSITIVE', unit: '百分比', qualitativeOptions: null },
  { id: 6, name: '各系统业务指标', dimension: '实用', polarity: 'NEUTRAL', unit: '流程数量等', qualitativeOptions: '["高","中","低"]' },
  { id: 9, name: '代码重复率', dimension: '好用', polarity: 'NEGATIVE', unit: '百分比', qualitativeOptions: null }
]

jest.mock('@/api/indicator', () => ({
  getIndicators: jest.fn(() => Promise.resolve({ data: mockIndicators })),
  getIndicatorData: jest.fn(() => Promise.resolve({
    data: [
      { indicatorId: 1, actualValue: 10, qualitativeValue: null },
      { indicatorId: 6, actualValue: null, qualitativeValue: '高' }
    ]
  })),
  saveIndicatorData: jest.fn(() => Promise.resolve({ data: null }))
}))

const { getSystems } = require('@/api/system')
const { getPeriods } = require('@/api/period')
const { getIndicators, getIndicatorData, saveIndicatorData } = require('@/api/indicator')

const localVue = createLocalVue()

// Suppress console warnings in tests
const originalWarn = console.warn
beforeAll(() => { console.warn = jest.fn() })
afterAll(() => { console.warn = originalWarn })

function mountComponent() {
  return shallowMount(DataEntry, {
    localVue,
    stubs: {
      'el-row': true,
      'el-col': true,
      'el-select': true,
      'el-option': true,
      'el-button': true,
      'el-empty': true,
      'el-table': true,
      'el-table-column': true,
      'el-input-number': true
    },
    mocks: {
      $message: {
        success: jest.fn(),
        warning: jest.fn(),
        error: jest.fn()
      }
    }
  })
}

// Helper: wait for all pending promises to resolve
async function flushPromises() {
  await new Promise(resolve => setTimeout(resolve, 0))
}

describe('DataEntry.vue', () => {
  beforeEach(() => {
    jest.clearAllMocks()
  })

  // ========================================================================
  // 初始化
  // ========================================================================

  it('created 钩子加载系统、期次、指标列表', async () => {
    mountComponent()
    await flushPromises()

    expect(getSystems).toHaveBeenCalledTimes(1)
    expect(getPeriods).toHaveBeenCalledTimes(1)
    expect(getIndicators).toHaveBeenCalledTimes(1)
  })

  it('初始状态: systemId 和 periodId 为 null', () => {
    const wrapper = mountComponent()
    expect(wrapper.vm.systemId).toBeNull()
    expect(wrapper.vm.periodId).toBeNull()
  })

  it('加载后 systems/periods/indicators 数据正确', async () => {
    const wrapper = mountComponent()
    await flushPromises()

    expect(wrapper.vm.systems).toHaveLength(2)
    expect(wrapper.vm.periods).toHaveLength(2)
    expect(wrapper.vm.indicators).toHaveLength(4)
  })

  // ========================================================================
  // 空状态
  // ========================================================================

  it('未选系统/期次时显示 el-empty', async () => {
    const wrapper = mountComponent()
    await flushPromises()

    expect(wrapper.find('el-empty-stub').exists()).toBe(true)
  })

  it('保存按钮在未选系统/期次时禁用', async () => {
    const wrapper = mountComponent()
    await flushPromises()

    const btn = wrapper.find('el-button-stub[type="primary"]')
    expect(btn.attributes('disabled')).toBeTruthy()
  })

  // ========================================================================
  // computed 属性
  // ========================================================================

  it('dimensions 按固定顺序过滤出有指标的维度', async () => {
    const wrapper = mountComponent()
    await flushPromises()

    // mockIndicators 包含 智能、实用、好用 三个维度
    expect(wrapper.vm.dimensions).toEqual(['实用', '好用', '智能'])
  })

  it('groupedIndicators 按维度正确分组', async () => {
    const wrapper = mountComponent()
    await flushPromises()

    const groups = wrapper.vm.groupedIndicators
    expect(groups['智能']).toHaveLength(2)
    expect(groups['实用']).toHaveLength(1)
    expect(groups['好用']).toHaveLength(1)
  })

  // ========================================================================
  // 数据加载
  // ========================================================================

  it('选择系统和期次后调用 getIndicatorData', async () => {
    const wrapper = mountComponent()
    await flushPromises()

    wrapper.vm.systemId = 1
    wrapper.vm.periodId = 1
    await wrapper.vm.loadData()
    await flushPromises()

    expect(getIndicatorData).toHaveBeenCalledWith({ systemId: 1, periodId: 1 })
  })

  it('loadData 回填定量数据到 formData', async () => {
    const wrapper = mountComponent()
    await flushPromises()

    wrapper.vm.systemId = 1
    wrapper.vm.periodId = 1
    await wrapper.vm.loadData()
    await flushPromises()

    expect(wrapper.vm.formData[1]).toBe(10)
  })

  it('loadData 回填定性数据到 qualData', async () => {
    const wrapper = mountComponent()
    await flushPromises()

    wrapper.vm.systemId = 1
    wrapper.vm.periodId = 1
    await wrapper.vm.loadData()
    await flushPromises()

    expect(wrapper.vm.qualData[6]).toBe('高')
  })

  it('loadData 未选系统时不发请求', async () => {
    const wrapper = mountComponent()
    await flushPromises()

    wrapper.vm.systemId = null
    wrapper.vm.periodId = 1
    await wrapper.vm.loadData()

    expect(getIndicatorData).not.toHaveBeenCalled()
  })

  // ========================================================================
  // parseOptions
  // ========================================================================

  it('parseOptions 解析合法 JSON 数组', () => {
    const wrapper = mountComponent()
    expect(wrapper.vm.parseOptions('["高","中","低"]')).toEqual(['高', '中', '低'])
  })

  it('parseOptions 非法 JSON 返回空数组', () => {
    const wrapper = mountComponent()
    expect(wrapper.vm.parseOptions('invalid')).toEqual([])
    expect(wrapper.vm.parseOptions('{not json')).toEqual([])
  })

  // ========================================================================
  // handleSave
  // ========================================================================

  it('handleSave 无数据时显示警告，不调用 API', async () => {
    const wrapper = mountComponent()
    await flushPromises()

    wrapper.vm.systemId = 1
    wrapper.vm.periodId = 1
    wrapper.vm.formData = {}
    wrapper.vm.qualData = {}

    await wrapper.vm.handleSave()

    expect(wrapper.vm.$message.warning).toHaveBeenCalledWith('请至少填写一项指标数据')
    expect(saveIndicatorData).not.toHaveBeenCalled()
  })

  it('handleSave 发送填入的定量数据', async () => {
    const wrapper = mountComponent()
    await flushPromises()

    wrapper.vm.systemId = 1
    wrapper.vm.periodId = 1
    wrapper.vm.formData = { 1: 15 }

    await wrapper.vm.handleSave()
    await flushPromises()

    expect(saveIndicatorData).toHaveBeenCalledTimes(1)
    const callArg = saveIndicatorData.mock.calls[0][0]
    expect(callArg.systemId).toBe(1)
    expect(callArg.periodId).toBe(1)
    expect(callArg.items).toEqual(
      expect.arrayContaining([
        expect.objectContaining({ indicatorId: 1, actualValue: 15 })
      ])
    )
  })

  it('handleSave 发送填入的定性数据', async () => {
    const wrapper = mountComponent()
    await flushPromises()

    wrapper.vm.systemId = 1
    wrapper.vm.periodId = 1
    wrapper.vm.qualData = { 6: '中' }

    await wrapper.vm.handleSave()
    await flushPromises()

    const callArg = saveIndicatorData.mock.calls[0][0]
    expect(callArg.items).toEqual(
      expect.arrayContaining([
        expect.objectContaining({ indicatorId: 6, qualitativeValue: '中' })
      ])
    )
  })

  it('handleSave 过滤空值项', async () => {
    const wrapper = mountComponent()
    await flushPromises()

    wrapper.vm.systemId = 1
    wrapper.vm.periodId = 1
    // 只填了指标1，其余指标无数据
    wrapper.vm.formData = { 1: 10 }

    await wrapper.vm.handleSave()
    await flushPromises()

    const callArg = saveIndicatorData.mock.calls[0][0]
    // 只应发送有值的指标，不含空值指标
    expect(callArg.items.length).toBeLessThan(mockIndicators.length)
  })

  it('handleSave 成功后显示成功消息', async () => {
    const wrapper = mountComponent()
    await flushPromises()

    wrapper.vm.systemId = 1
    wrapper.vm.periodId = 1
    wrapper.vm.formData = { 1: 10 }

    await wrapper.vm.handleSave()
    await flushPromises()

    expect(wrapper.vm.$message.success).toHaveBeenCalledWith('保存成功')
  })

  it('handleSave 期间 saving 为 true，完成后恢复 false', async () => {
    const wrapper = mountComponent()
    await flushPromises()

    wrapper.vm.systemId = 1
    wrapper.vm.periodId = 1
    wrapper.vm.formData = { 1: 10 }

    const promise = wrapper.vm.handleSave()
    // 保存进行中时 saving 应为 true
    expect(wrapper.vm.saving).toBe(true)

    await promise
    await flushPromises()

    expect(wrapper.vm.saving).toBe(false)
  })
})
