import mongoose, { Schema, Document, Types } from 'mongoose';

export interface IInventoryLog extends Document {
  product_id: Types.ObjectId;
  staff_id: Types.ObjectId;
  type: string;           // import, export, adjustment
  quantity: number;
  stock_before: number;
  stock_after: number;
  reason?: string;
  created_at: Date;
  updated_at: Date;
}

const InventoryLogSchema: Schema = new Schema(
  {
    product_id: {
      type: Schema.Types.ObjectId,
      ref: 'Product',
      required: true,
    },
    staff_id: {
      type: Schema.Types.ObjectId,
      ref: 'Staff',
      required: true,
    },
    type: {
      type: String,
      enum: ['import', 'export', 'adjustment'],
      required: true,
    },
    quantity: {
      type: Number,
      required: true,
    },
    stock_before: {
      type: Number,
      required: true,
    },
    stock_after: {
      type: Number,
      required: true,
    },
    reason: {
      type: String,
      trim: true,
    },
  },
  {
    timestamps: { createdAt: 'created_at', updatedAt: 'updated_at' },
  }
);

InventoryLogSchema.index({ product_id: 1 });
InventoryLogSchema.index({ staff_id: 1 });

export default mongoose.model<IInventoryLog>('InventoryLog', InventoryLogSchema);
