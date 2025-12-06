/**
 * Professional Logger Service
 * Provides structured, environment-aware logging with log levels
 * 
 * Features:
 * - Log levels: DEBUG, INFO, WARN, ERROR
 * - Timestamp prefixes for all logs
 * - Color-coded console output
 * - Production mode shows only errors
 * - Structured logging support
 */
import { Injectable } from '@angular/core';
import { environment } from '@env/environment';

export enum LogLevel {
  DEBUG = 0,
  INFO = 1,
  WARN = 2,
  ERROR = 3,
  NONE = 4
}

interface LogConfig {
  level: LogLevel;
  enableConsole: boolean;
  enableTimestamp: boolean;
  enableColors: boolean;
}

interface StructuredLog {
  level: string;
  message: string;
  timestamp: string;
  context?: string;
  data?: any;
  error?: Error;
}

@Injectable({
  providedIn: 'root'
})
export class LoggerService {
  private config: LogConfig;
  
  private readonly LOG_COLORS: Record<number, string> = {
    [LogLevel.DEBUG]: '#9e9e9e',
    [LogLevel.INFO]: '#2196f3',
    [LogLevel.WARN]: '#ff9800',
    [LogLevel.ERROR]: '#f44336'
  };
  
  private readonly LOG_ICONS: Record<number, string> = {
    [LogLevel.DEBUG]: '🔍',
    [LogLevel.INFO]: 'ℹ️',
    [LogLevel.WARN]: '⚠️',
    [LogLevel.ERROR]: '❌'
  };

  constructor() {
    this.config = {
      level: environment.production ? LogLevel.ERROR : LogLevel.DEBUG,
      enableConsole: true,
      enableTimestamp: true,
      enableColors: !environment.production
    };
  }

  /**
   * Set log level dynamically
   */
  setLogLevel(level: LogLevel): void {
    this.config.level = level;
  }

  /**
   * Debug level logging - for development debugging
   */
  debug(message: string, context?: string, ...data: any[]): void {
    this.log(LogLevel.DEBUG, message, context, data);
  }

  /**
   * Info level logging - for general information
   */
  info(message: string, context?: string, ...data: any[]): void {
    this.log(LogLevel.INFO, message, context, data);
  }

  /**
   * Warning level logging - for potential issues
   */
  warn(message: string, context?: string, ...data: any[]): void {
    this.log(LogLevel.WARN, message, context, data);
  }

  /**
   * Error level logging - for errors and exceptions
   */
  error(message: string, error?: Error, context?: string): void {
    this.log(LogLevel.ERROR, message, context, [], error);
  }

  /**
   * Log HTTP request (for interceptor use)
   */
  httpRequest(method: string, url: string, body?: any): void {
    if (!environment.production) {
      this.debug(`→ ${method} ${url}`, 'HTTP', body);
    }
  }

  /**
   * Log HTTP response (for interceptor use)
   */
  httpResponse(method: string, url: string, status: number, duration: number): void {
    if (!environment.production) {
      const statusColor = status >= 400 ? LogLevel.ERROR : status >= 300 ? LogLevel.WARN : LogLevel.INFO;
      this.log(statusColor, `← ${method} ${url} [${status}] (${duration}ms)`, 'HTTP');
    }
  }

  /**
   * Log HTTP error (always logs in any environment)
   */
  httpError(method: string, url: string, status: number, error: any, duration: number): void {
    this.error(`← ${method} ${url} [${status}] (${duration}ms)`, error, 'HTTP');
  }

  /**
   * Group related logs
   */
  group(label: string): void {
    if (this.shouldLog(LogLevel.DEBUG)) {
      console.group(label);
    }
  }

  /**
   * End log group
   */
  groupEnd(): void {
    if (this.shouldLog(LogLevel.DEBUG)) {
      console.groupEnd();
    }
  }

  /**
   * Create a child logger with a specific context
   */
  createChild(context: string): ContextLogger {
    return new ContextLogger(this, context);
  }

  /**
   * Log application startup
   */
  logAppStart(): void {
    if (!environment.production) {
      console.log(
        '%c NETFLIX %c Clone %c v1.0.0 ',
        'background: #e50914; color: white; font-weight: bold; padding: 4px 8px; border-radius: 4px 0 0 4px;',
        'background: #333; color: white; font-weight: bold; padding: 4px 0;',
        'background: #666; color: white; padding: 4px 8px; border-radius: 0 4px 4px 0;'
      );
      console.log('%cEnvironment: Development', 'color: #2196f3; font-weight: bold;');
      console.log('%cAPI URL: ' + environment.apiUrl, 'color: #9e9e9e;');
      console.log('%c───────────────────────────────────', 'color: #333;');
    }
  }

  /**
   * Core logging implementation
   */
  private log(level: LogLevel, message: string, context?: string, data: any[] = [], error?: Error): void {
    if (!this.shouldLog(level)) return;

    const timestamp = this.getTimestamp();
    const levelName = LogLevel[level];
    const icon = this.LOG_ICONS[level];
    const contextStr = context ? `[${context}]` : '';
    
    if (this.config.enableColors && !environment.production) {
      this.logWithColors(level, timestamp, levelName, icon, contextStr, message, data, error);
    } else {
      this.logPlain(level, timestamp, levelName, contextStr, message, data, error);
    }

    // Create structured log for potential remote logging
    const structuredLog: StructuredLog = {
      level: levelName,
      message,
      timestamp,
      context,
      data: data.length > 0 ? data : undefined,
      error
    };

    // In production, send errors to remote logging service
    if (environment.production && level === LogLevel.ERROR) {
      this.sendToRemote(structuredLog);
    }
  }

  private logWithColors(
    level: LogLevel,
    timestamp: string,
    levelName: string,
    icon: string,
    context: string,
    message: string,
    data: any[],
    error?: Error
  ): void {
    const color = this.LOG_COLORS[level];
    const prefix = `%c${timestamp} %c${icon} ${levelName}%c ${context}`;
    const styles = [
      'color: #9e9e9e;',
      `color: ${color}; font-weight: bold;`,
      'color: #673ab7; font-weight: bold;'
    ];

    switch (level) {
      case LogLevel.DEBUG:
        console.debug(prefix, ...styles, message, ...data);
        break;
      case LogLevel.INFO:
        console.info(prefix, ...styles, message, ...data);
        break;
      case LogLevel.WARN:
        console.warn(prefix, ...styles, message, ...data);
        break;
      case LogLevel.ERROR:
        console.error(prefix, ...styles, message, error || '', ...data);
        break;
    }
  }

  private logPlain(
    level: LogLevel,
    timestamp: string,
    levelName: string,
    context: string,
    message: string,
    data: any[],
    error?: Error
  ): void {
    const prefix = `[${timestamp}] [${levelName}]${context}`;
    
    switch (level) {
      case LogLevel.DEBUG:
        console.debug(prefix, message, ...data);
        break;
      case LogLevel.INFO:
        console.info(prefix, message, ...data);
        break;
      case LogLevel.WARN:
        console.warn(prefix, message, ...data);
        break;
      case LogLevel.ERROR:
        console.error(prefix, message, error || '', ...data);
        break;
    }
  }

  private shouldLog(level: LogLevel): boolean {
    return this.config.enableConsole && level >= this.config.level;
  }

  private getTimestamp(): string {
    const now = new Date();
    return now.toTimeString().split(' ')[0] + '.' + now.getMilliseconds().toString().padStart(3, '0');
  }

  private sendToRemote(log: StructuredLog): void {
    // Placeholder for remote logging integration (Sentry, LogRocket, etc.)
    // In production, this would send logs to a remote service
    // Example: this.http.post('/api/v1/logs', log).subscribe();
  }
}

/**
 * Context-aware logger for specific modules/components
 */
export class ContextLogger {
  constructor(private parent: LoggerService, private context: string) {}

  debug(message: string, ...data: any[]): void {
    this.parent.debug(message, this.context, ...data);
  }

  info(message: string, ...data: any[]): void {
    this.parent.info(message, this.context, ...data);
  }

  warn(message: string, ...data: any[]): void {
    this.parent.warn(message, this.context, ...data);
  }

  error(message: string, error?: Error): void {
    this.parent.error(message, error, this.context);
  }
}
