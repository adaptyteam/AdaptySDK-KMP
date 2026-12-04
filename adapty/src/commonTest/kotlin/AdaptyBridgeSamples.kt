/**
 * Native bridge payloads as captured by the React Native SDK integration suite
 * (`src/__tests__/integration/shared/bridge-samples` and the flow / onboarding event samples).
 * They are what the iOS and Android SDKs really send, so decoding them checks the KMP wire models
 * against the native side rather than against payloads the tests build themselves.
 */
internal object AdaptyBridgeSamples {

    private const val FLOW_PLACEMENT = """{
        "developer_id": "test_placement",
        "ab_test_name": "test_ab",
        "audience_name": "all_users",
        "revision": 1,
        "placement_audience_version_id": "v1"
    }"""

    private const val FLOW_VARIATION = """{
        "placement": $FLOW_PLACEMENT,
        "paywall_id": "paywall_test_placement",
        "paywall_name": "test_placement",
        "variation_id": "variation_123",
        "products": [{
            "vendor_product_id": "com.example.product",
            "adapty_product_id": "adapty_product",
            "access_level_id": "premium",
            "product_type": "subscription"
        }]
    }"""

    const val GET_FLOW_RESPONSE = """{"success": {
        "placement": $FLOW_PLACEMENT,
        "flow_id": "flow_test_placement",
        "flow_name": "test_placement",
        "variation_id": "variation_123",
        "variation_name": "Variation A",
        "variations": [$FLOW_VARIATION],
        "ui_schema": {
            "layouts": [{"flow_layout_id": "layout1"}],
            "grids": [{"platforms": "all", "h_breakpoints": [320], "cells": [0]}]
        },
        "response_created_at": 1704067200000
    }}"""

    const val MAKE_PURCHASE_RESPONSE_CANCELLED = """{"success": {"type": "user_cancelled"}}"""

    const val FLOW_VIEW_ID = "9EC086AC-BE4F-4FB2-AABE-8AD31AF03BDF"

    const val FLOW_VIEW_APPEARED = """{
        "id": "flow_view_did_appear",
        "view": {
            "id": "$FLOW_VIEW_ID",
            "placement_id": "3968c273-f247-4b9f-bd90-305be39d6414",
            "variation_id": "3968c273-f247-4b9f-bd90-305be39d6414",
            "locale": "es"
        }
    }"""
}
