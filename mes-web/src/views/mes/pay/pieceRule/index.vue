<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryRef" size="small" inline>
      <el-form-item label="物料编码">
        <el-input v-model="queryParams.itemCode" placeholder="物料编码" clearable @keyup.enter.native="handleQuery"/>
      </el-form-item>
      <el-form-item label="工序编码">
        <el-input v-model="queryParams.processCode" placeholder="工序编码" clearable @keyup.enter.native="handleQuery"/>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="el-icon-search" @click="handleQuery">搜索</el-button>
        <el-button icon="el-icon-refresh" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button type="primary" icon="el-icon-plus" size="mini" @click="handleAdd">新增</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="success" icon="el-icon-edit" size="mini" :disabled="single" @click="handleUpdate">修改</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="danger" icon="el-icon-delete" size="mini" :disabled="multiple" @click="handleDelete">删除</el-button>
      </el-col>
    </el-row>

    <el-table v-loading="loading" :data="list" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55"/>
      <el-table-column prop="itemCode" label="物料编码" width="140"/>
      <el-table-column prop="processCode" label="工序编码" width="120"/>
      <el-table-column prop="pricingMethod" label="计价方式" width="140"/>
      <el-table-column prop="price" label="单价" width="100"/>
      <el-table-column prop="ngDeductionRatio" label="不良扣减比例" width="120"/>
      <el-table-column prop="effectiveFrom" label="生效自" width="160"/>
      <el-table-column prop="effectiveTo" label="失效至" width="160"/>
      <el-table-column prop="priority" label="优先级" width="90"/>
      <el-table-column prop="status" label="状态" width="80">
        <template slot-scope="scope">
          <el-tag :type="scope.row.status === 1 ? 'success' : 'info'">{{ scope.row.status === 1 ? '启用' : '停用' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="remark" label="备注"/>
    </el-table>

    <pagination v-show="total>0" :total="total" :page.sync="queryParams.pageNum" :limit.sync="queryParams.pageSize" @pagination="getList"/>

    <el-dialog :title="title" :visible.sync="open" width="600px">
      <el-form :model="form" ref="formRef" label-width="110px">
        <el-form-item label="物料编码" prop="itemCode">
          <el-input v-model="form.itemCode" placeholder="物料编码"/>
        </el-form-item>
        <el-form-item label="工序编码" prop="processCode">
          <el-input v-model="form.processCode" placeholder="工序编码"/>
        </el-form-item>
        <el-form-item label="计价方式" prop="pricingMethod">
          <el-select v-model="form.pricingMethod" placeholder="选择">
            <el-option label="合格数" value="QUALIFIED"/>
            <el-option label="总报工数" value="TOTAL"/>
            <el-option label="合格扣不良" value="QUALIFIED_MINUS_NG"/>
          </el-select>
        </el-form-item>
        <el-form-item label="单价" prop="price">
          <el-input-number v-model="form.price" :precision="4" :step="0.1" style="width: 100%"/>
        </el-form-item>
        <el-form-item label="不良扣减比例" prop="ngDeductionRatio">
          <el-input-number v-model="form.ngDeductionRatio" :precision="4" :step="0.1" :min="0" :max="1" style="width: 100%"/>
        </el-form-item>
        <el-form-item label="生效时间" prop="effectiveFrom">
          <el-date-picker v-model="form.effectiveFrom" type="datetime" placeholder="生效时间" style="width:100%"/>
        </el-form-item>
        <el-form-item label="失效时间" prop="effectiveTo">
          <el-date-picker v-model="form.effectiveTo" type="datetime" placeholder="失效时间" style="width:100%"/>
        </el-form-item>
        <el-form-item label="优先级" prop="priority">
          <el-input-number v-model="form.priority" :min="1" :max="999" style="width: 100%"/>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-switch v-model="form.status" :active-value="1" :inactive-value="0"/>
        </el-form-item>
        <el-form-item label="备注">
          <el-input type="textarea" v-model="form.remark" />
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="open=false">取消</el-button>
        <el-button type="primary" @click="submitForm">确定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { listPieceRule, getPieceRule, addPieceRule, updatePieceRule, delPieceRule } from '@/api/mes/pay/pieceRule'

export default {
  name: 'PieceRule',
  data () {
    return {
      loading: false,
      list: [],
      total: 0,
      title: '',
      open: false,
      single: true,
      multiple: true,
      ids: [],
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        itemCode: undefined,
        processCode: undefined
      },
      form: {}
    }
  },
  created () {
    this.getList()
  },
  methods: {
    getList () {
      this.loading = true
      listPieceRule(this.queryParams).then(res => {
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
      this.ids = selection.map(item => item.id)
      this.single = selection.length !== 1
      this.multiple = selection.length === 0
    },
    handleAdd () {
      this.form = { status: 1, pricingMethod: 'QUALIFIED', priority: 1, ngDeductionRatio: 1 }
      this.open = true
      this.title = '新增计价规则'
    },
    handleUpdate () {
      if (!this.ids.length) return
      getPieceRule(this.ids[0]).then(res => {
        this.form = res.data
        this.open = true
        this.title = '修改计价规则'
      })
    },
    submitForm () {
      if (this.form.id) {
        updatePieceRule(this.form).then(() => {
          this.$message.success('修改成功')
          this.open = false
          this.getList()
        })
      } else {
        addPieceRule(this.form).then(() => {
          this.$message.success('新增成功')
          this.open = false
          this.getList()
        })
      }
    },
    handleDelete () {
      if (!this.ids.length) return
      this.$confirm('确认删除选中数据？').then(() => {
        return delPieceRule(this.ids.join(','))
      }).then(() => {
        this.$message.success('删除成功')
        this.getList()
      })
    }
  }
}
</script>

