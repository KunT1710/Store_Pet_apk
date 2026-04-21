import mongoose, { Schema, Document, Types } from 'mongoose';

export interface IOrderItem extends Document {
  order_id: Types.ObjectId;
  item_type: string;       // service | product
  item_id: Types.ObjectId; // ref to Service or Product
  item_name: string;
  quantity: number;
  unit_price: number;
  total_price: number;
  notes?: string;
  created_at: Date;
  updated_at: Date;
}

const OrderItemSchema: Schema = new Schema(
  {
    order_id: {
      type: Schema.Types.ObjectId,
      ref: 'Order',
      required: true,
    },
    item_type: {
      type: String,
      enum: ['service', 'product'],
      required: true,
    },
    item_id: {
      type: Schema.Types.ObjectId,
      required: true,
    },
    item_name: {
      type: String,
      required: true,
      trim: true,
    },
    quantity: {
      type: Number,
      required: true,
      default: 1,
    },
    unit_price: {
      type: Number,
      required: true,
    },
    total_price: {
      type: Number,
      required: true,
    },
    notes: {
      type: String,
    },
  },
  {
    timestamps: { createdAt: 'created_at', updatedAt: 'updated_at' },
  }
);

OrderItemSchema.index({ order_id: 1 });

export default mongoose.model<IOrderItem>('OrderItem', OrderItemSchema);
