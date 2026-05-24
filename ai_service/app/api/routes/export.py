from urllib.parse import quote
from fastapi import APIRouter, HTTPException
from fastapi.responses import PlainTextResponse, Response
from app.models.schemas import Itinerary, TripDetailResponse
from app.services.export_service import itinerary_to_markdown, itinerary_to_pdf_bytes
from app.services.storage_service import get_itinerary_by_trip_id

router = APIRouter(prefix="/export", tags=["export"])

def _build_inline_filename_header(filename: str) -> dict[str, str]:
    return {
        "Content-Disposition": f"inline; filename*=UTF-8''{quote(filename)}",
    }

@router.get("/{trip_id}/markdown", response_class=PlainTextResponse)
def export_trip_markdown(trip_id: str) -> PlainTextResponse:
    trip_detail = get_itinerary_by_trip_id(trip_id)
    if trip_detail is None:
        raise HTTPException(status_code=404, detail="Trip not found.")
    return export_markdown_direct(trip_detail)

@router.post("/markdown", response_class=PlainTextResponse)
def export_markdown_direct(request: TripDetailResponse) -> PlainTextResponse:
    markdown = itinerary_to_markdown(request)
    return PlainTextResponse(
        content=markdown,
        media_type="text/markdown; charset=utf-8",
        headers=_build_inline_filename_header(f"{request.trip_id}.md"),
    )

@router.get("/{trip_id}/pdf", response_class=Response)
def export_trip_pdf(trip_id: str) -> Response:
    trip_detail = get_itinerary_by_trip_id(trip_id)
    if trip_detail is None:
        raise HTTPException(status_code=404, detail="Trip not found.")
    return export_pdf_direct(trip_detail)

@router.post("/pdf", response_class=Response)
def export_pdf_direct(request: TripDetailResponse) -> Response:
    try:
        pdf_bytes = itinerary_to_pdf_bytes(request)
    except RuntimeError as exc:
        raise HTTPException(status_code=503, detail=str(exc)) from exc
    return Response(
        content=pdf_bytes,
        media_type="application/pdf",
        headers=_build_inline_filename_header(f"{request.trip_id}.pdf"),
    )
