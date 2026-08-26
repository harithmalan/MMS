"""Unit tests for the pure logic in api_server.py (sharpness check and demand
forecasting). Run from this directory with: pytest test_api_server.py

Importing api_server loads the real CNN model and class map, so this is a
somewhat heavier "unit" test than usual - but it exercises the actual
production functions rather than a re-implementation of them.
"""
from PIL import Image

from api_server import _sharpness_variance, compute_demand_forecast


def _solid_image(color=(120, 120, 120), size=(224, 224)):
    return Image.new("RGB", size, color=color)


def _checkerboard_image(size=(224, 224)):
    img = Image.new("RGB", size)
    pixels = img.load()
    for x in range(size[0]):
        for y in range(size[1]):
            if (x // 8 + y // 8) % 2 == 0:
                pixels[x, y] = (0, 0, 0)
            else:
                pixels[x, y] = (255, 255, 255)
    return img


class TestSharpnessVariance:
    def test_flat_image_has_zero_variance(self):
        assert _sharpness_variance(_solid_image()) == 0.0

    def test_textured_image_has_high_variance(self):
        assert _sharpness_variance(_checkerboard_image()) > 1000

    def test_sharp_image_scores_higher_than_flat_image(self):
        flat = _sharpness_variance(_solid_image())
        sharp = _sharpness_variance(_checkerboard_image())
        assert sharp > flat


class TestComputeDemandForecast:
    def test_empty_history_returns_unknown_trend_and_zero_prediction(self):
        result = compute_demand_forecast([])
        assert result["predicted_kg"] == 0
        assert result["trend"] == "unknown"
        assert result["confidence"] == "low"
        assert result["data_points_used"] == 0

    def test_single_point_is_a_low_confidence_carry_forward(self):
        result = compute_demand_forecast(
            [{"date": "2026-08-20", "actualQuantityKg": 60}]
        )
        assert result["predicted_kg"] == 60.0
        assert result["trend"] == "stable"
        assert result["confidence"] == "low"
        assert result["data_points_used"] == 1

    def test_clearly_rising_series_is_detected_as_rising(self):
        history = [
            {"date": "2026-08-06", "actualQuantityKg": 80},
            {"date": "2026-08-13", "actualQuantityKg": 90},
            {"date": "2026-08-20", "actualQuantityKg": 100},
        ]
        result = compute_demand_forecast(history)
        assert result["trend"] == "rising"
        assert result["predicted_kg"] > 100
        assert result["data_points_used"] == 3

    def test_clearly_falling_series_is_detected_as_falling(self):
        history = [
            {"date": "2026-08-06", "actualQuantityKg": 100},
            {"date": "2026-08-13", "actualQuantityKg": 85},
            {"date": "2026-08-20", "actualQuantityKg": 70},
        ]
        result = compute_demand_forecast(history)
        assert result["trend"] == "falling"
        assert result["predicted_kg"] < 70

    def test_flat_series_is_detected_as_stable(self):
        history = [
            {"date": "2026-08-06", "actualQuantityKg": 50},
            {"date": "2026-08-13", "actualQuantityKg": 51},
            {"date": "2026-08-20", "actualQuantityKg": 49},
        ]
        result = compute_demand_forecast(history)
        assert result["trend"] == "stable"

    def test_confidence_scales_with_number_of_data_points(self):
        def series(n):
            return [
                {"date": f"2026-01-{i + 1:02d}", "actualQuantityKg": 50 + i}
                for i in range(n)
            ]

        assert compute_demand_forecast(series(2))["confidence"] == "low"
        assert compute_demand_forecast(series(5))["confidence"] == "medium"
        assert compute_demand_forecast(series(8))["confidence"] == "high"

    def test_entries_missing_date_or_quantity_are_skipped(self):
        history = [
            {"date": "2026-08-06", "actualQuantityKg": 80},
            {"date": None, "actualQuantityKg": 999},
            {"actualQuantityKg": 999},
            {"date": "2026-08-13"},
            {"date": "2026-08-20", "actualQuantityKg": 90},
        ]
        result = compute_demand_forecast(history)
        assert result["data_points_used"] == 2

    def test_falls_back_to_expected_quantity_when_actual_is_missing_or_zero(self):
        history = [
            {"date": "2026-08-06", "actualQuantityKg": 0, "expectedQuantityKg": 40},
            {"date": "2026-08-13", "expectedQuantityKg": 45},
        ]
        result = compute_demand_forecast(history)
        assert result["data_points_used"] == 2

    def test_predicted_kg_never_goes_negative(self):
        history = [
            {"date": "2026-08-06", "actualQuantityKg": 10},
            {"date": "2026-08-13", "actualQuantityKg": 1},
            {"date": "2026-08-20", "actualQuantityKg": 0.1},
        ]
        result = compute_demand_forecast(history)
        assert result["predicted_kg"] >= 0
