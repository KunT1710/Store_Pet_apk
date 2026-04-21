import mongoose, { Schema, Document, Types } from 'mongoose';

export interface IPetMedicalRecord extends Document {
  pet_id: Types.ObjectId;
  staff_id: Types.ObjectId;
  visit_date: Date;
  symptoms?: string;
  diagnosis?: string;
  treatment?: string;
  notes?: string;
  created_at: Date;
  updated_at: Date;
}

const PetMedicalRecordSchema: Schema = new Schema(
  {
    pet_id: {
      type: Schema.Types.ObjectId,
      ref: 'Pet',
      required: true,
    },
    staff_id: {
      type: Schema.Types.ObjectId,
      ref: 'Staff',
      required: true,
    },
    visit_date: {
      type: Date,
      required: true,
    },
    symptoms: {
      type: String,
    },
    diagnosis: {
      type: String,
    },
    treatment: {
      type: String,
    },
    notes: {
      type: String,
    },
  },
  {
    timestamps: { createdAt: 'created_at', updatedAt: 'updated_at' },
  }
);

PetMedicalRecordSchema.index({ pet_id: 1 });
PetMedicalRecordSchema.index({ staff_id: 1 });

export default mongoose.model<IPetMedicalRecord>('PetMedicalRecord', PetMedicalRecordSchema);
