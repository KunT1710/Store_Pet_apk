import mongoose, { Schema, Document, Types } from 'mongoose';

export interface IAppointment extends Document {
  customer_id: Types.ObjectId;
  pet_id: Types.ObjectId;
  staff_id?: Types.ObjectId;
  appointment_date: Date;
  appointment_time: string;
  status: string;
  notes?: string;
  created_at: Date;
  updated_at: Date;
}

const AppointmentSchema: Schema = new Schema(
  {
    customer_id: {
      type: Schema.Types.ObjectId,
      ref: 'Customer',
      required: true,
    },
    pet_id: {
      type: Schema.Types.ObjectId,
      ref: 'Pet',
      required: true,
    },
    staff_id: {
      type: Schema.Types.ObjectId,
      ref: 'Staff',
    },
    appointment_date: {
      type: Date,
      required: true,
    },
    appointment_time: {
      type: String,
      required: true,
    },
    status: {
      type: String,
      enum: ['pending', 'confirmed', 'in_progress', 'completed', 'cancelled'],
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

AppointmentSchema.index({ customer_id: 1 });
AppointmentSchema.index({ pet_id: 1 });
AppointmentSchema.index({ staff_id: 1 });
AppointmentSchema.index({ appointment_date: 1 });

export default mongoose.model<IAppointment>('Appointment', AppointmentSchema);
