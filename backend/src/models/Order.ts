import mongoose, { Schema, Document, Types } from 'mongoose';

export interface IOrder extends Document {
  customer_id: Types.ObjectId;
  pet_id?: Types.ObjectId;
  appointment_id?: Types.ObjectId;
  promotion_id?: Types.ObjectId;
  staff_id?: Types.ObjectId;
  order_type: string;
  subtotal: number;
  discount_amount: number;
  total_amount: number;
  status: string;
  payment_status: string;
  notes?: string;
  created_at: Date;
  updated_at: Date;
}

const OrderSchema: Schema = new Schema(
  {
    customer_id: {
      type: Schema.Types.ObjectId,
      ref: 'Customer',
      required: true,
    },
    pet_id: {
      type: Schema.Types.ObjectId,
      ref: 'Pet',
    },
    appointment_id: {
      type: Schema.Types.ObjectId,
      ref: 'Appointment',
    },
    promotion_id: {
      type: Schema.Types.ObjectId,
      ref: 'Promotion',
    },
    staff_id: {
      type: Schema.Types.ObjectId,
      ref: 'Staff',
    },
    order_type: {
      type: String,
      enum: ['service', 'product', 'mixed'],
      default: 'service',
    },
    subtotal: {
      type: Number,
      required: true,
      default: 0,
    },
    discount_amount: {
      type: Number,
      default: 0,
    },
    total_amount: {
      type: Number,
      required: true,
      default: 0,
    },
    status: {
      type: String,
      enum: ['pending', 'confirmed', 'processing', 'completed', 'cancelled'],
      default: 'pending',
    },
    payment_status: {
      type: String,
      enum: ['unpaid', 'partial', 'paid', 'refunded'],
      default: 'unpaid',
    },
    notes: {
      type: String,
    },
  },
  {
    timestamps: { createdAt: 'created_at', updatedAt: 'updated_at' },
  }
);

OrderSchema.index({ customer_id: 1 });
OrderSchema.index({ pet_id: 1 });
OrderSchema.index({ staff_id: 1 });
OrderSchema.index({ created_at: -1 });

export default mongoose.model<IOrder>('Order', OrderSchema);
