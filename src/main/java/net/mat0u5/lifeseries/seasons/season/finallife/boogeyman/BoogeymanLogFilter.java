package net.mat0u5.lifeseries.seasons.season.finallife.boogeyman;

import net.mat0u5.lifeseries.LifeSeries;
import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Marker;
import org.apache.logging.log4j.core.Logger;
import org.apache.logging.log4j.core.LoggerContext;
import org.apache.logging.log4j.core.filter.AbstractFilter;
import org.apache.logging.log4j.message.Message;
import org.apache.logging.log4j.message.ParameterizedMessage;

public class BoogeymanLogFilter extends AbstractFilter {
	private static final ThreadLocal<Boolean> relogging = ThreadLocal.withInitial(() -> false);
	private static boolean created = false;

	public static void create() {
		if (created) return;
		try {
			if (!(LogManager.getContext(false) instanceof LoggerContext context)) return;

			context.getConfiguration().addFilter(new BoogeymanLogFilter());
			context.updateLoggers();
			created = true;
		} catch (Throwable e) {
			LifeSeries.LOGGER.warn("Failed to create the boogeyman log filter", e);
		}
	}

	@Override
	public Result filter(Logger logger, Level level, Marker marker, String msg, Object... params) {
		if (shouldSkip(logger, level) || msg == null) {
			return Result.NEUTRAL;
		}
		ParameterizedMessage message = new ParameterizedMessage(msg, params);
		return relog(logger, level, marker, message.getFormattedMessage(), message.getThrowable());
	}

	@Override
	public Result filter(Logger logger, Level level, Marker marker, Object msg, Throwable t) {
		if (shouldSkip(logger, level) || msg == null) {
			return Result.NEUTRAL;
		}
		return relog(logger, level, marker, String.valueOf(msg), t);
	}

	@Override
	public Result filter(Logger logger, Level level, Marker marker, Message msg, Throwable t) {
		if (shouldSkip(logger, level) || msg == null) {
			return Result.NEUTRAL;
		}
		return relog(logger, level, marker, msg.getFormattedMessage(), t != null ? t : msg.getThrowable());
	}

	private static boolean shouldSkip(Logger logger, Level level) {
		if (relogging.get() || !BoogeymanAnonymizer.hasLogTokens()) {
			return true;
		}
		return logger == null || level == null || !level.isMoreSpecificThan(logger.getLevel());
	}

	private static Result relog(Logger logger, Level level, Marker marker, String message, Throwable throwable) {
		try {
			String sanitized = BoogeymanAnonymizer.sanitizeLog(message);
			if (sanitized.equals(message)) return Result.NEUTRAL;
			relogging.set(true);
			logger.log(level, marker, sanitized, throwable);
			return Result.DENY;
		} catch (Throwable e) {
			return Result.NEUTRAL;
		} finally {
			relogging.set(false);
		}
	}
}
