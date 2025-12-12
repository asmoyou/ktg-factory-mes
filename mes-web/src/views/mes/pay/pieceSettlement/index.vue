<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryRef" size="small" inline>
      <el-form-item label="结算单号">
        <el-input v-model="queryParams.settlementCode" placeholder="结算单号" clearable @keyup.enter.native="handleQuery"/>
      </el-form-item>
      <el-form-item label="状态">
        <el-select v-model="queryParams.status" placeholder="状态" clearable>
          <el-option label="草稿" value="DRAFT"/>
          <el-option label="已确认" value="CONFIRMED"/>
          <el-option label="作废" value="VOID"/>
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="el-icon-search" @click="handleQuery">搜索</el-button>
        <el-button icon="el-icon-refresh" @click="resetQuery">重置</el-button>
        <el-button type="warning" icon="el-icon-download" @click="handleExport">导出</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button type="primary" icon="el-icon-plus" size="mini" @click="openGenerate">生成结算</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="success" icon="el-icon-check" size="mini" :disabled="single" @click="handleConfirm">确认</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="danger" icon="el-icon-close" size="mini" :disabled="single" @click="handleVoid">作废</el-button>
      </el-col>
    </el-row>

    <el-table v-loading="loading" :data="list" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55"/>
      <el-table-column prop="settlementCode" label="结算单号" width="180"/>
      <el-table-column prop="periodFrom" label="开始时间" width="160"/>
      <el-table-column prop="periodTo" label="结束时间" width="160"/>
      <el-table-column prop="targetName" label="对象" width="180"/>
      <el-table-column prop="totalQty" label="总计价数量" width="120"/>
      <el-table-column prop="totalAmount" label="总金额" width="120"/>
      <el-table-column prop="status" label="状态" width="100"/>
      <el-table-column prop="createTime" label="创建时间" width="160"/>
    </el-table>

    <pagination v-show="total>0" :total="total" :page.sync="queryParams.pageNum" :limit.sync="queryParams.pageSize" @pagination="getList"/>

    <el-dialog title="生成结算单" :visible.sync="generateOpen" width="500px">
      <el-form :model="generateForm" label-width="120px">
        <el-form-item label="开始时间">
          <el-date-picker v-model="generateForm.from" type="datetime" placeholder="开始" style="width:100%"/>
        </el-form-item>
        <el-form-item label="结束时间">
          <el-date-picker v-model="generateForm.to" type="datetime" placeholder="结束" style="width:100%"/>
        </el-form-item>
        <el-form-item label="人员(逗号分隔)">
          <el-input v-model="generateForm.userNames" placeholder="如：workerA,workerB"/>
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button @click="generateOpen=false">取消</el-button>
        <el-button type="primary" @click="submitGenerate">生成</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { listPieceSettlement, generateSettlement, confirmSettlement, voidSettlement, exportSettlement } from '@/api/mes/pay/pieceSettlement'

export default {
  name: 'PieceSettlement',
  data () {
    return {
      loading: false,
      list: [],
      total: 0,
      single: true,
      ids: [],
      queryParams: { pageNum: 1, pageSize: 10 },
      generateOpen: false,
      generateForm: {
        from: '',
        to: '',
        userNames: ''
      }
    }
  },
  created () {
    this.getList()
  },
  methods: {
    getList () {
      this.loading = true
      listPieceSettlement(this.queryParams).then(res => {
        this.list = res.rows
        this.total = res.total
        this.loading = false
      })
    },
    handleQuery () {
      this.queryParams.pageNum = 1
      this.getList()
    },
    resetQuery () {
      this.queryParams = { pageNum: 1, pageSize: 10 }
      this.getList()
    },
    handleSelectionChange (selection) {
      this.ids = selection.map(i => i.id)
      this.single = selection.length !== 1
    },
    openGenerate () {
      this.generateForm = { from: '', to: '', userNames: '' }
      this.generateOpen = true
    },
    submitGenerate () {
      const names = this.generateForm.userNames ? this.generateForm.userNames.split(',').map(s => s.trim()).filter(Boolean) : []
      generateSettlement({
        from: this.generateForm.from,
        to: this.generateForm.to,
        userNames: names
      }).then(() => {
        this.$message.success('生成成功')
        this.generateOpen = false
        this.getList()
      })
    },
    handleConfirm () {
      if (!this.ids.length) return
      confirmSettlement(this.ids[0]).then(() => {
        this.$message.success('已确认')
        this.getList()
      })
    },
    handleVoid () {
      if (!this.ids.length) return
      voidSettlement(this.ids[0]).then(() => {
        this.$message.success('已作废')
        this.getList()
      })
    },
    handleExport () {
      exportSettlement(this.queryParams).then(res => {
        const blob = new Blob([res])
        const url = window.URL.createObjectURL(blob)
        const link = document.createElement('a')
        link.href = url
        link.download = 'piece-settlement.xlsx'
        link.click()
        window.URL.revokeObjectURL(url)
      })
    }
  }
}
</script>

