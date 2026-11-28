<?php
header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=utf-8");

$c = new mysqli("localhost", "root", "", "scoladaydb");
if ($c->connect_errno) {
    $info = array(
        "result" => "ERROR",
        "message" => $c->connect_error
    );
    echo json_encode($info);
    die();
}
$c->set_charset("UTF8");

if ($_SERVER['REQUEST_METHOD'] === 'POST' && isset($_POST['id'])) {
    $id = (int) $_POST['id'];
    $mode = trim($_POST['mode'] ?? 'full');

    if ($mode === 'toggle') {
        $isDone = (int) ($_POST['is_done'] ?? 0);
        $sql = "UPDATE notes SET is_done = ? WHERE id = ?";
        $stmt = $c->prepare($sql);
        $stmt->bind_param("ii", $isDone, $id);
    } else {
        $title = trim($_POST['title'] ?? '');
        $note = trim($_POST['note'] ?? '');
        $subject = trim($_POST['subject'] ?? '-');
        $category = trim($_POST['category'] ?? 'Morning');
        $dueDate = trim($_POST['due_date'] ?? '');
        $isMarked = (int) ($_POST['is_marked'] ?? 0);
        $isDone = (int) ($_POST['is_done'] ?? 0);
        $imageUrl = trim($_POST['image_url'] ?? '');

        if (empty($title)) {
            echo json_encode(array("result" => "ERROR", "message" => "title is required"));
            die();
        }

        $sql = "UPDATE notes SET title = ?, note = ?, subject = ?, category = ?, due_date = ?, is_marked = ?, is_done = ?, image_url = ? WHERE id = ?";
        $stmt = $c->prepare($sql);
        $stmt->bind_param("sssssiisi", $title, $note, $subject, $category, $dueDate, $isMarked, $isDone, $imageUrl, $id);
    }

    if ($stmt->execute()) {
        echo json_encode(array("result" => "SUCCESS", "message" => "Note updated successfully"));
    } else {
        echo json_encode(array("result" => "ERROR", "message" => $stmt->error));
    }

    $stmt->close();
} else {
    echo json_encode(array("result" => "ERROR", "message" => "id and POST method are required"));
}

$c->close();
?>