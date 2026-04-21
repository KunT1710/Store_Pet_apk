import { Request, Response, NextFunction } from 'express';

/**
 * Global error handler middleware
 */
export const errorHandler = (
  err: Error,
  _req: Request,
  res: Response,
  _next: NextFunction
): void => {
  console.error('❌ Error:', err.message);

  if (err.name === 'ValidationError') {
    res.status(400).json({
      message: 'Dữ liệu không hợp lệ',
      error: err.message,
    });
    return;
  }

  if (err.name === 'CastError') {
    res.status(400).json({
      message: 'ID không hợp lệ',
      error: err.message,
    });
    return;
  }

  // Duplicate key error (MongoDB E11000)
  if ((err as any).code === 11000) {
    res.status(409).json({
      message: 'Dữ liệu đã tồn tại',
      error: err.message,
    });
    return;
  }

  res.status(500).json({
    message: 'Lỗi server nội bộ',
    error: process.env.NODE_ENV === 'development' ? err.message : undefined,
  });
};
