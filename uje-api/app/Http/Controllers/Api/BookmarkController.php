<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use Illuminate\Http\Request;

use App\Models\Bookmark;

class BookmarkController extends Controller
{
    public function index(Request $request) {
        $query = Bookmark::where('user_id', $request->user()->id);
        if ($request->has('book_id')) {
            $query->where('book_id', $request->book_id);
        }
        return response()->json($query->latest()->get());
    }

    public function store(Request $request) {
        $request->validate([
            'book_id' => 'required',
            'chapter_id' => 'required',
            'position' => 'required|integer',
        ]);
        
        $bookmark = Bookmark::create([
            'user_id' => $request->user()->id,
            'book_id' => $request->book_id,
            'chapter_id' => $request->chapter_id,
            'position' => $request->position,
            'text' => $request->text,
            'note' => $request->note
        ]);
        
        return response()->json($bookmark, 201);
    }

    public function destroy(Request $request, $id) {
        Bookmark::where('user_id', $request->user()->id)->findOrFail($id)->delete();
        return response()->json(null, 204);
    }
}
