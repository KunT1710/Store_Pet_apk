import mongoose, { Schema, Document, Types } from 'mongoose';

export interface IVaccination extends Document {
  pet_id: Types.ObjectId;
  vaccine_name: string;
  dose_number: number;
  vaccination_date: Date;
  next_due_date?: Date;
  notes?: string;
  created_at: Date;
  updated_at: Date;
}

const VaccinationSchema: Schema = new Schema(
  {
    pet_id: {
      type: Schema.Types.ObjectId,
      ref: 'Pet',
      required: true,
    },
    vaccine_name: {
      type: String,
      required: true,
      trim: true,
    },
    dose_number: {
      type: Number,
      required: true,
    },
    vaccination_date: {
      type: Date,
      required: true,
    },
    next_due_date: {
      type: Date,
    },
    notes: {
      type: String,
    },
  },
  {
    timestamps: { createdAt: 'created_at', updatedAt: 'updated_at' },
  }
);

VaccinationSchema.index({ pet_id: 1 });

export default mongoose.model<IVaccination>('Vaccination', VaccinationSchema);
