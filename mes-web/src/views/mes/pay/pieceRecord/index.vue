<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryRef" size="small" inline>
      <el-form-item label="物料编码">
        <el-input v-model="queryParams.itemCode" placeholder="物料编码" clearable @keyup.enter.native="handleQuery"/>
      </el-form-item>
      <el-form-item label="工序编码">
        <el-input v-model="queryParams.processCode" placeholder="工序编码" clearable @keyup.enter.native="handleQuery"/>
      </el-form-item>
      <el-form-item label="报工人">
        <el-input v-model="queryParams.userName" placeholder="报工人" clearable @keyup.enter.native="handleQuery"/>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="el-icon-search" @click="handleQuery">搜索</el-button>
        <el-button icon="el-icon-refresh" @click="resetQuery">重置</el-button>
        <el-button type="warning" icon="el-icon-download" @click="handleExport">导出</el-button>
      </el-form-item>
    </el-form>

    <el-table v-loading="loading" :data="list">
      <el-table-column prop="id" label="ID" width="80"/>
      <el-table-column prop="feedbackId" label="报工ID" width="90"/>
      <el-table-column prop="itemCode" label="物料编码" width="140"/>
      <el-table-column prop="processCode" label="工序编码" width="120"/>
      <el-table-column prop="userName" label="报工人" width="120"/>
      <el-table-column prop="qtyOk" label="合格数" width="100"/>
      <el-table-column prop="qtyNg" label="不良数" width="100"/>
      <el-table-column prop="qtyPriced" label="计价数量" width="110"/>
      <el-table-column prop="unitPrice" label="单价" width="100"/>
      <el-table-column prop="amount" label="金额" width="120"/>
      <el-table-column prop="status" label="状态" width="100"/>
      <el-table-column prop="createTime" label="创建时间" width="160"/>
      <el-table-column prop="remark" label="备注"/>
    </el-table>

    <pagination v-show="total>0" :total="total" :page.sync="queryParams.pageNum" :limit.sync="queryParams.pageSize" @pagination="getList"/>
  </div>
</template>

<script>
import { listPieceRecord, exportPieceRecord } from '@/api/mes/pay/pieceRecord'

export default {
  name: 'PieceRecord',
  data () {
    return {
      loading: false,
      list: [],
      total: 0,
      queryParams: {
        pageNum: 1,
        pageSize: 10
      }
    }
  },
  created () {
    this.getList()
  },
  methods: {
    getList () {
      this.loading = true
      listPieceRecord(this.queryParams).then(res => {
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
    handleExport () {
      exportPieceRecord(this.queryParams).then(res => {
        const blob = new Blob([res])
        const url = window.URL.createObjectURL(blob)
        const link = document.createElement('a')
        link.href = url
        link.download = 'piece-record.xlsx'
        link.click()
        window.URL.revokeObjectURL(url)
      })
    }
  }
}
</script>

