import mongoose, { Schema, Document, Types } from 'mongoose';

export interface IStaff extends Document {
  user_id: Types.ObjectId;
  employee_code: string;
  position: string;
  hire_date: Date;
  is_working: boolean;
  created_at: Date;
  updated_at: Date;
}

const StaffSchema: Schema = new Schema(
  {
    user_id: {
      type: Schema.Types.ObjectId,
      ref: 'User',
      required: true,
      unique: true,
    },
    employee_code: {
      type: String,
      required: true,
      unique: true,
      trim: true,
    },
    position: {
      type: String,
      required: true,
      trim: true,
    },
    hire_date: {
      type: Date,
      required: true,
    },
    is_working: {
      type: Boolean,
      default: true,
    },
  },
  {
    timestamps: { createdAt: 'created_at', updatedAt: 'updated_at' },
  }
);

export default mongoose.model<IStaff>('Staff', StaffSchema);
