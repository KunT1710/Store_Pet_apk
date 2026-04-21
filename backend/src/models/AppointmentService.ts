import mongoose, { Schema, Document, Types } from 'mongoose';

export interface IAppointmentService extends Document {
  appointment_id: Types.ObjectId;
  service_id: Types.ObjectId;
  price: number;
  notes?: string;
  created_at: Date;
  updated_at: Date;
}

const AppointmentServiceSchema: Schema = new Schema(
  {
    appointment_id: {
      type: Schema.Types.ObjectId,
      ref: 'Appointment',
      required: true,
    },
    service_id: {
      type: Schema.Types.ObjectId,
      ref: 'Service',
      required: true,
    },
    price: {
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

AppointmentServiceSchema.index({ appointment_id: 1 });

export default mongoose.model<IAppointmentService>('AppointmentService', AppointmentServiceSchema);
