import mongoose from 'mongoose';

const connectDB = async (): Promise<void> => {
  try {
    // Đọc từ biến môi trường, fallback về local
    const mongoURI = process.env.MONGODB_URI || 'mongodb://localhost:27017/store_pet';

    console.log('⏳ Đang kết nối MongoDB...');
    // Log URI nhưng ẩn password đi để bảo mật
    console.log("MONGO_URI:", mongoURI.replace(/:([^:@]{3,})@/, ':***@'));

    await mongoose.connect(mongoURI, {
      serverSelectionTimeoutMS: 10000, // timeout 10s
    });

    console.log('✅ MongoDB connected successfully');

    // Connection event listeners
    mongoose.connection.on('disconnected', () => {
      console.log('⚠️ MongoDB disconnected');
    });

    mongoose.connection.on('error', (err) => {
      console.error('❌ MongoDB error:', err);
    });
  } catch (error) {
    console.error('❌ MongoDB connection failed:', error);
    console.error('💡 Hãy chắc chắn mạng ổn định và MongoDB Cluster đang hoạt động!');
    process.exit(1);
  }
};

export default connectDB;
