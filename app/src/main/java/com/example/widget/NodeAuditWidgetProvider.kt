package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import com.example.data.AuditProfile
import com.example.data.CurrencyMode
import com.example.data.DecisionVerdict
import java.util.Locale

class NodeAuditWidgetProvider : AppWidgetProvider() {

  override fun onUpdate(
    context: Context,
    appWidgetManager: AppWidgetManager,
    appWidgetIds: IntArray,
  ) {
    appWidgetIds.forEach { widgetId ->
      updateWidget(context, appWidgetManager, widgetId)
    }
  }

  companion object {
    private const val PREFS_NAME = "node_audit_widget"
    private const val KEY_PROFILE_NAME = "profile_name"
    private const val KEY_READINESS = "readiness"
    private const val KEY_VERDICT_LABEL = "verdict_label"
    private const val KEY_VERDICT_NAME = "verdict_name"
    private const val KEY_MONTHLY_COST = "monthly_cost"

    fun saveAndUpdate(context: Context, profile: AuditProfile) {
      val appContext = context.applicationContext
      val fmt = if (profile.calculator.currency == CurrencyMode.USD) "%.2f" else "%.0f"
      val costText =
        "${profile.calculator.currency.symbol}${String.format(Locale.US, fmt, profile.calculator.monthlyTotalCost)}"
      appContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        .edit()
        .putString(KEY_PROFILE_NAME, profile.name)
        .putInt(KEY_READINESS, profile.readinessPercent)
        .putString(KEY_VERDICT_LABEL, profile.verdict.labelBn)
        .putString(KEY_VERDICT_NAME, profile.verdict.name)
        .putString(KEY_MONTHLY_COST, costText)
        .apply()

      val manager = AppWidgetManager.getInstance(appContext)
      val ids = manager.getAppWidgetIds(ComponentName(appContext, NodeAuditWidgetProvider::class.java))
      ids.forEach { id -> updateWidget(appContext, manager, id) }
    }

    private fun updateWidget(
      context: Context,
      manager: AppWidgetManager,
      widgetId: Int,
    ) {
      val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
      val profileName = prefs.getString(KEY_PROFILE_NAME, "Craftly পাইলট অডিট") ?: "Craftly পাইলট অডিট"
      val readiness = prefs.getInt(KEY_READINESS, 0)
      val verdictLabel =
        prefs.getString(KEY_VERDICT_LABEL, DecisionVerdict.HOLD_AND_VERIFY.labelBn)
          ?: DecisionVerdict.HOLD_AND_VERIFY.labelBn
      val verdictName = prefs.getString(KEY_VERDICT_NAME, DecisionVerdict.HOLD_AND_VERIFY.name)
      val monthlyCost = prefs.getString(KEY_MONTHLY_COST, "৳0") ?: "৳0"

      val verdictColor =
        when (verdictName) {
          DecisionVerdict.PROCEED_CAUTIOUSLY.name -> Color.parseColor("#34D399")
          DecisionVerdict.HIGH_RISK_AVOID.name -> Color.parseColor("#FB7185")
          else -> Color.parseColor("#FBBF24")
        }

      val launchIntent = Intent(context, MainActivity::class.java)
      val pendingIntent =
        PendingIntent.getActivity(
          context,
          0,
          launchIntent,
          PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

      val views = RemoteViews(context.packageName, R.layout.widget_node_audit).apply {
        setTextViewText(R.id.widget_profile_name, profileName)
        setTextViewText(R.id.widget_readiness, "$readiness%")
        setTextViewText(R.id.widget_verdict_pill, verdictLabel)
        setTextColor(R.id.widget_verdict_pill, verdictColor)
        setTextColor(R.id.widget_readiness, verdictColor)
        setTextViewText(R.id.widget_monthly_cost, monthlyCost)
        setOnClickPendingIntent(R.id.widget_root, pendingIntent)
      }
      manager.updateAppWidget(widgetId, views)
    }
  }
}
