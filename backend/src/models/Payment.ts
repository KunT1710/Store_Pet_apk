import mongoose, { Schema, Document, Types } from 'mongoose';

export interface IPayment extends Document {
  order_id: Types.ObjectId;
  payment_method: string;
  amount: number;
  transaction_code?: string;
  payment_date: Date;
  status: string;
  notes?: string;
  created_at: Date;
  updated_at: Date;
}

const PaymentSchema: Schema = new Schema(
  {
    order_id: {
      type: Schema.Types.ObjectId,
      ref: 'Order',
      required: true,
    },
    payment_method: {
      type: String,
      enum: ['cash', 'bank_transfer', 'credit_card', 'e_wallet', 'other'],
      required: true,
    },
    amount: {
      type: Number,
      required: true,
    },
    transaction_code: {
      type: String,
      trim: true,
    },
    payment_date: {
      type: Date,
      required: true,
      default: Date.now,
    },
    status: {
      type: String,
      enum: ['pending', 'completed', 'failed', 'refunded'],
      default: 'pending',
    },
    notes: {
      type: String,
    },
  },
  {
    timestamps: { createdAt: 'created_at', updatedAt: 'updated_at' },
  }
);

PaymentSchema.index({ order_id: 1 });

export default mongoose.model<IPayment>('Payment', PaymentSchema);
